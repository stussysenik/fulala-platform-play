// ============================================================================
// TV signage — public screen render. Faithful port of the Nuxt
// server/api/tv/[slug].get.ts. Resolves menu-category sections against the
// live menu, surfaces the published canvas doc (if any) for the live-canvas
// render, and the per-screen display-active flag for standby mode. No auth.
// ============================================================================
package controllers

import javax.inject._
import play.api.mvc.*
import upickle.default.*
import fulala.server.{Repo, TvResponse, TvScreenView, TvSectionView}
import fulala.shared.MenuItem

@Singleton
class TvController @Inject()(cc: ControllerComponents, repo: Repo) extends AbstractController(cc):

  // GET /api/tv/:slug  →  { screen, sections, liveDoc, displayActive }
  def screen(slug: String): Action[AnyContent] = Action {
    repo.getTvScreen(slug) match
      case None => NotFound(write(Map("error" -> "screen not found")))
      case Some(tv) =>
        val menu = repo.listMenuByCategory()
        val sections = repo.getDisplaySections(slug).map { s =>
          val cfg = parseConfig(s.config)
          val items = cfg.get("type") match
            case Some("menu-category") =>
              val catName = cfg.getOrElse("category", "")
              menu.find(_.category.name == catName).map(_.items).getOrElse(Nil)
            case _ => Nil
          TvSectionView(s.id, cfg, items)
        }
        val liveDoc = repo.getCanvasDoc(slug)
        val displayActive = repo.getSetting(s"display.active.$slug").forall(_ != "0")
        Ok(write(TvResponse(
          TvScreenView(tv.title, tv.subtitle), sections, liveDoc, displayActive,
        )))
  }

  // Parse the section's JSON config text into a String map. The Nuxt config
  // carries string fields (type, title, category); fall back to an empty map.
  private def parseConfig(raw: String): Map[String, String] =
    if raw == null || raw.isBlank then Map.empty
    else
      try read[Map[String, String]](raw)
      catch case _ => Map.empty
end TvController
