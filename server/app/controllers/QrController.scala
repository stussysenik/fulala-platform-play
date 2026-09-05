// ============================================================================
// QR — the "scan a code at the table" flow. Faithful port of the Nuxt
// server/api/qr/*.ts. Idempotent: scanning an already-open session returns it.
// ============================================================================
package controllers

import javax.inject._
import play.api.mvc._
import upickle.default._
import fulala.server.{AuthService, Repo, Domain}
import fulala.shared.{DiningTable, QrCode, ScanResult, ScanTable, ScanSession}

@Singleton
class QrController @Inject()(cc: ControllerComponents, auth: AuthService, repo: Repo) extends AbstractController(cc):

  // POST /api/qr/scan  { token }  →  open (or reuse) a table session
  def scan(): Action[AnyContent] = Action { implicit request =>
    try
      val body = request.body.asJson.map(_.toString).getOrElse("{}")
      val token = read[Map[String, String]](body).getOrElse("token", "")
      if token.isEmpty then BadRequest(write(Map("error" -> "token is required")))
      else
        // Distinguish an unknown token (invalid) from a rotated-out one (inactive).
        val existing = repo.lookupQrToken(token)
        if existing.isDefined && !existing.get then
          UnprocessableEntity(write(Map("error" -> "QR code inactive")))
        else
          val table = repo.getDiningTableByToken(token)
          if table.isEmpty then BadRequest(write(Map("error" -> "Invalid or inactive QR code")))
          else
            val t = table.get
            val isNew = repo.getOpenTableSession(t.id).isEmpty
            val session = repo.openTableSession(t.id)
            Ok(write(ScanResult(
              ScanTable(t.id, t.label, t.seats, t.status),
              ScanSession(session.token),
              isNew = isNew,
            )))
    catch case _: Exception => BadRequest(write(Map("error" -> "invalid request")))
  }

  // GET /api/qr/table?token=<sessionToken>  →  resolve an open table session
  def table(): Action[AnyContent] = Action { implicit request =>
    val token = request.getQueryString("token").getOrElse("")
    if token.isEmpty then BadRequest(write(Map("error" -> "token is required")))
    else
      val session = repo.getTableSessionByToken(token)
      if session.isEmpty then NotFound(write(Map("error" -> "session not found")))
      else Ok(write(Map("session" -> session)))
  }

  // GET /api/qr/tables  →  active tables with their active QR token (staff)
  def tables(): Action[AnyContent] = Action { implicit request =>
    val rows = repo.listActiveQrTableTokens()
    Ok(write(rows))
  }
