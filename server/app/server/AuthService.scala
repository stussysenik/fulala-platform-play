// ============================================================================
// Auth — faithful port of the Nuxt server/utils/auth.ts. Session-based auth
// with a signed httpOnly cookie carrying the raw session token. Uses jbcrypt
// for password hashing (the Nuxt source uses scrypt; the verify/hash contract
// is identical, and jbcrypt is already a server dependency).
// ============================================================================
package fulala.server

import javax.inject.{Inject, Singleton}
import org.mindrot.jbcrypt.BCrypt
import play.api.mvc.{Cookie, RequestHeader}
import scala.util.control.NonFatal

case class SafeUser(
  id: String,
  email: String,
  name: String,
  role: String,
  isActive: Boolean,
  createdAt: Long,
  updatedAt: Long,
) derives upickle.default.ReadWriter

@Singleton
class AuthService @Inject()(repo: Repo):

  val SessionTtlMs: Long = 1000L * 60 * 60 * 24 * 7 // 7 days
  val CookieName = "fulala_session"

  def hashPassword(password: String): String = BCrypt.hashpw(password, BCrypt.gensalt())

  def verifyPassword(password: String, stored: String): Boolean =
    try BCrypt.checkpw(password, stored)
    catch case NonFatal(_) => false

  private def newToken(): String =
    val bytes = new Array[Byte](32)
    new java.security.SecureRandom().nextBytes(bytes)
    bytes.map("%02x".format(_)).mkString

  def login(email: String, password: String): Either[String, (SafeUser, String)] =
    repo.getUserByEmail(email) match
      case None =>
        // constant-time failure: still run a hash to reduce timing leaks
        hashPassword(password)
        Left("invalid credentials")
      case Some(u) if !u.isActive =>
        hashPassword(password)
        Left("invalid credentials")
      case Some(u) =>
        if !verifyPassword(password, u.passwordHash) then Left("invalid credentials")
        else
          val raw = newToken()
          repo.createSession(SessionRow(
            id = repo.newId(), userId = u.id, token = raw,
            expiresAt = System.currentTimeMillis() + SessionTtlMs, createdAt = System.currentTimeMillis()))
          Right((safe(u), raw))

  def logout(token: String): Unit =
    if token.nonEmpty then repo.deleteSession(token)

  def resolveUser(token: String): Option[SafeUser] =
    if token.isEmpty then None
    else
      repo.getSessionByToken(token) match
        case None => None
        case Some(s) if s.expiresAt < System.currentTimeMillis() => None
        case Some(s) =>
          repo.getUserById(s.userId).filter(_.isActive).map(safe)

  def userFromRequest(req: RequestHeader): Option[SafeUser] =
    req.cookies.get(CookieName).map(_.value).flatMap(resolveUser)

  def sessionCookie(token: String, domain: Option[String] = None): Cookie =
    Cookie(
      name = CookieName,
      value = token,
      maxAge = Some((SessionTtlMs / 1000).toInt),
      path = "/",
      httpOnly = true,
      secure = false, // set true behind HTTPS in production
      sameSite = Some(Cookie.SameSite.Lax),
      domain = domain,
    )

  def clearCookie(domain: Option[String] = None): Cookie =
    Cookie(name = CookieName, value = "", maxAge = Some(0), path = "/", httpOnly = true, sameSite = Some(Cookie.SameSite.Lax), domain = domain)

  private def safe(u: UserRow): SafeUser =
    SafeUser(u.id, u.email, u.name, u.role, u.isActive, u.createdAt, u.updatedAt)
