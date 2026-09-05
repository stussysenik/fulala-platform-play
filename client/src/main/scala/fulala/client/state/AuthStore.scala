// ============================================================================
// AuthStore — client-side session. Faithful port of the Nuxt useAuth.ts.
// Holds the resolved user (server also carries the session in an httpOnly
// cookie; Api.scala sends it same-origin). Drives admin guards + login flow.
//   user        ── current user or null
//   ready       ── session check completed
//   login       ── POST /api/auth/login, keeps user in memory
//   logout      ── POST /api/auth/logout, clears user
//   fetchMe     ── GET /api/auth/me (call once on boot)
//   hasRole     ── rank(waiter=1,kitchen=2,manager=3,owner=4) >= rank(min)
// ============================================================================
package fulala.client.state

import com.raquo.laminar.api.L.*
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global

case class SessionUser(
  id: String,
  email: String,
  name: String,
  role: String,
  isActive: Boolean,
  createdAt: Long,
  updatedAt: Long,
) derives ReadWriter

object AuthStore:
  // Capability set per role — mirrors the Nuxt utils/actor.ts ROLE_CAPABILITIES.
  // Used by admin UI to show/hide management features.
  private val roleCaps: Map[String, Set[String]] = Map(
    "owner" -> Set(
      "menu:read", "menu:write", "menu:delete", "order:read", "order:write", "order:refund",
      "kitchen:read", "kitchen:write", "inventory:read", "inventory:write", "procurement:read",
      "procurement:write", "store:read", "store:write", "staff:read", "staff:write",
      "analytics:read", "game:play",
    ),
    "manager" -> Set(
      "menu:read", "menu:write", "order:read", "order:write", "order:refund", "kitchen:read",
      "inventory:read", "inventory:write", "procurement:read", "procurement:write", "store:read",
      "staff:read", "analytics:read", "game:play",
    ),
    "kitchen" -> Set("menu:read", "order:read", "kitchen:read", "kitchen:write", "inventory:read", "game:play"),
    "waiter"  -> Set("menu:read", "order:read", "order:write", "kitchen:read", "store:read", "game:play"),
    "guest"   -> Set("menu:read", "order:read", "order:write", "game:play"),
  )

  private val userVar = Var[Option[SessionUser]](None)
  private val readyVar = Var[Boolean](false)

  val user: Signal[Option[SessionUser]] = userVar.signal
  val ready: Signal[Boolean] = readyVar.signal
  val isAuthenticated: Signal[Boolean] = userVar.signal.map(_.isDefined)
  val role: Signal[Option[String]] = userVar.signal.map(_.map(_.role))

  def currentUser(): Option[SessionUser] = userVar.now()
  def isReady(): Boolean = readyVar.now()

  /** Call once on boot to resolve the session cookie into a user. */
  def fetchMe(): Unit =
    val fut = Api.get[SessionUser]("/api/auth/me")
    fut.foreach { u => userVar.set(Some(u)); readyVar.set(true) }
    fut.failed.foreach { _ => userVar.set(None); readyVar.set(true) }

  private case class AuthResponse(user: SessionUser, token: String) derives ReadWriter

  def login(email: String, password: String): Unit =
    val body = write(Map("email" -> email, "password" -> password))
    val fut = Api.post[AuthResponse]("/api/auth/login", body)
    fut.foreach { resp => userVar.set(Some(resp.user)) }

  def logout(): Unit =
    val fut = Api.post[Map[String, String]]("/api/auth/logout", "{}")
    fut.foreach { _ => userVar.set(None) }
    fut.failed.foreach { _ => userVar.set(None) }

  def hasRole(min: String): Boolean =
    val rank = Map("waiter" -> 1, "kitchen" -> 2, "manager" -> 3, "owner" -> 4)
    userVar.now().exists(u => rank.getOrElse(u.role, 0) >= rank.getOrElse(min, 0))

  def can(cap: String): Boolean =
    userVar.now().exists(u => roleCaps.getOrElse(u.role, Set.empty).contains(cap))
end AuthStore
