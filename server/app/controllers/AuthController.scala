package controllers

import javax.inject._
import play.api.mvc._
import upickle.default._
import fulala.server.{AuthService, SafeUser}

@Singleton
class AuthController @Inject()(cc: ControllerComponents, auth: AuthService) extends AbstractController(cc):

  case class LoginInput(email: String, password: String) derives ReadWriter
  case class AuthResponse(user: SafeUser, token: String) derives ReadWriter
  case class MeResponse(user: SafeUser) derives ReadWriter

  // POST /api/auth/login
  def login(): Action[AnyContent] = Action { implicit request =>
    val body = request.body.asJson.map(_.toString).getOrElse("{}")
    try
      val input = read[LoginInput](body)
      auth.login(input.email, input.password) match
        case Left(msg) => Unauthorized(write(Map("error" -> msg)))
        case Right((user, token)) =>
          Ok(write(AuthResponse(user, token)))
            .withCookies(auth.sessionCookie(token))
    catch case _: Exception => BadRequest(write(Map("error" -> "invalid request")))
  }

  // POST /api/auth/logout
  def logout(): Action[AnyContent] = Action { implicit request =>
    request.cookies.get(auth.CookieName).foreach(c => auth.logout(c.value))
    Ok(write(Map("ok" -> true))).withCookies(auth.clearCookie())
  }

  // GET /api/auth/me
  def me(): Action[AnyContent] = Action { implicit request =>
    auth.userFromRequest(request) match
      case None => Unauthorized(write(Map("error" -> "not authenticated")))
      case Some(user) => Ok(write(MeResponse(user)))
  }
