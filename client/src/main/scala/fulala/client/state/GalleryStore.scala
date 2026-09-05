// ============================================================================
// Gallery store — public gallery images + categories. Faithful port of the
// Nuxt pages/gallery.vue data layer. Fetches once from GET /api/gallery.
// ============================================================================
package fulala.client.state

import com.raquo.laminar.api.L.*
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global

case class GalleryImage(
  id: String,
  title: Option[String],
  category: String,
  url: String,
  sortOrder: Int = 0,
  createdAt: Long = 0L,
) derives ReadWriter

case class GalleryCategory(name: String) derives ReadWriter

case class GalleryData(images: List[GalleryImage], categories: List[GalleryCategory]) derives ReadWriter

object GalleryStore:
  private val imagesVar = Var[List[GalleryImage]](Nil)
  private val categoriesVar = Var[List[GalleryCategory]](Nil)
  private val loadedVar = Var[Boolean](false)

  val images: Signal[List[GalleryImage]] = imagesVar.signal
  val categories: Signal[List[GalleryCategory]] = categoriesVar.signal
  val loaded: Signal[Boolean] = loadedVar.signal

  def load(): Unit =
    if loadedVar.now() then return
    loadedVar.set(true) // mark in-flight; the fetch either populates or leaves empty
    Api.get[GalleryData]("/api/gallery").foreach { data =>
      imagesVar.set(data.images)
      categoriesVar.set(data.categories)
    }

  def currentImages(): List[GalleryImage] = imagesVar.now()
