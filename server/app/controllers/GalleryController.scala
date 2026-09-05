// ============================================================================
// Gallery — public gallery images + categories. Faithful port of the Nuxt
// server/api/gallery.get.ts. No auth: gallery is a marketing surface.
// ============================================================================
package controllers

import javax.inject._
import play.api.mvc._
import upickle.default._
import fulala.server.{Repo, GalleryResponse, CategoryName}

@Singleton
class GalleryController @Inject()(cc: ControllerComponents, repo: Repo) extends AbstractController(cc):

  // GET /api/gallery  →  { images, categories }
  def index(): Action[AnyContent] = Action {
    val images = repo.listGalleryImages()
    val categories = repo.listGalleryCategories().map(CategoryName(_))
    Ok(write(GalleryResponse(images, categories)))
  }
