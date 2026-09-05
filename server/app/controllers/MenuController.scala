// ============================================================================
// Menu — public catalog endpoints. Faithful port of the Nuxt
// server/api/menu/*.ts. No auth: the menu is what a guest scans to order.
// ============================================================================
package controllers

import javax.inject._
import play.api.mvc._
import upickle.default._
import fulala.server.Repo
import fulala.shared.DishCategory

@Singleton
class MenuController @Inject()(cc: ControllerComponents, repo: Repo) extends AbstractController(cc):

  // GET /api/menu  →  categories with their items, ordered for display
  def index(): Action[AnyContent] = Action { implicit request =>
    Ok(write(repo.listMenuByCategory()))
  }

  // GET /api/menu/flat  →  all available items (search / autocomplete)
  def flat(): Action[AnyContent] = Action { implicit request =>
    Ok(write(repo.listMenuItems()))
  }
