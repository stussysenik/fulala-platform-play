package controllers

import javax.inject._
import play.api.mvc._
import scala.concurrent.ExecutionContext

@Singleton
class HomeController @Inject()(cc: ControllerComponents)(implicit ec: ExecutionContext) extends AbstractController(cc):
  def index() = Action { implicit request: Request[AnyContent] =>
    Ok.sendFile(
      new java.io.File("server/public/index.html"),
      inline = true
    ).as("text/html")
  }
