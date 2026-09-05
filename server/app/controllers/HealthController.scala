package controllers

import javax.inject._
import play.api.mvc._
import upickle.default.write

@Singleton
class HealthController @Inject()(cc: ControllerComponents) extends AbstractController(cc):
  def index() = Action { implicit request: Request[AnyContent] =>
    Ok(upickle.default.write(Map("status" -> "ok", "service" -> "fulala-platform-play")))
  }
