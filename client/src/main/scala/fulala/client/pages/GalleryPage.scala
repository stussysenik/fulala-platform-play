// ============================================================================
// /gallery — masonry grid + lightbox. Faithful port of the Nuxt gallery.vue:
// category filter, keyboard nav (Esc/←/→), body scroll lock while open.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L._
import com.raquo.laminar.api.features.unitArrows
import fulala.client.state.{GalleryStore, GalleryImage, LocaleStore}
import org.scalajs.dom

object GalleryPage:
  def apply(): HtmlElement =
    val _ = EventStream.fromValue(()).foreach(_ => GalleryStore.load())(unsafeWindowOwner)

    val activeCategoryVar = Var("all")
    val lightboxIndexVar = Var(Option.empty[Int])

    val filtered = Signal.combine(GalleryStore.images, activeCategoryVar.signal).map {
      case (imgs, "all") => imgs
      case (imgs, cat)   => imgs.filter(_.category == cat)
    }

    def openLightbox(index: Int): Unit =
      lightboxIndexVar.set(Some(index))
      dom.document.body.style.overflow = "hidden"
    def closeLightbox(): Unit =
      lightboxIndexVar.set(None)
      dom.document.body.style.overflow = ""
    def step(delta: Int): Unit =
      val imgs = filtered.now()
      if imgs.nonEmpty then
        val cur = lightboxIndexVar.now().getOrElse(0)
        val next = (cur + delta + imgs.length) % imgs.length
        lightboxIndexVar.set(Some(next))

    // Keyboard nav (mirrors Nuxt onMounted keydown listener).
    val keyHandler = dom.window.addEventListener("keydown", (e: dom.KeyboardEvent) =>
      if lightboxIndexVar.now().isDefined then
        e.key match
          case "Escape"     => closeLightbox()
          case "ArrowRight" => step(1)
          case "ArrowLeft"  => step(-1)
          case _ =>
    )

    div(
      cls := "gallery-page",

      // header
      div(cls := "gallery-header",
        h1(cls := "gallery-title", child.text <-- LocaleStore.t("gallery.title", "Gallery")),
        p(cls := "gallery-sub", child.text <-- LocaleStore.t("gallery.subtitle", "")),
      ),

      // category filter
      div(cls := "gallery-filters",
        filterPill("all", activeCategoryVar),
        children <-- GalleryStore.categories.signal.map { cats =>
          cats.map(c => filterPill(c.name, activeCategoryVar))
        },
      ),

      // masonry grid
      child <-- filtered.map { imgs =>
        if imgs.isEmpty then
          div(cls := "gallery-empty", child.text <-- LocaleStore.t("gallery.empty", ""))
        else
          div(cls := "gallery-masonry",
            imgs.zipWithIndex.map { case (img, idx) =>
              button(cls := "gallery-thumb", onClick.preventDefault --> { openLightbox(idx) },
                img(src := img.url, alt := img.title.getOrElse("Gallery image"), cls := "gallery-thumb-img"),
                img.title.map(t => div(cls := "gallery-thumb-cap", t)),
              )
            },
          )
      },

      // lightbox
      child.maybe <-- lightboxIndexVar.signal.combineWith(filtered).map {
        case (Some(idx), imgs) if idx < imgs.length =>
          val img = imgs(idx)
          Some(div(cls := "lightbox-overlay", onClick --> { closeLightbox() },
            button(cls := "lightbox-close", "✕", onClick.preventDefault --> { closeLightbox() }),
            button(cls := "lightbox-prev", "‹",
              onClick.stopPropagation.preventDefault --> { step(-1) }),
            button(cls := "lightbox-next", "›",
              onClick.stopPropagation.preventDefault --> { step(1) }),
            div(cls := "lightbox-stage", onClick.stopPropagation --> {},
              img(src := img.url, alt := img.title.getOrElse(""), cls := "lightbox-img"),
              img.title.map(t => p(cls := "lightbox-cap", t)),
            ),
            div(cls := "lightbox-count", s"${idx + 1} / ${imgs.length}"),
          ))
        case _ => None
      },
    )

  private def filterPill(value: String, activeVar: Var[String]): HtmlElement =
    button(
      cls := "gallery-filter",
      cls.toggle("gallery-filter-active") <-- activeVar.signal.map(_ == value),
      child.text <-- LocaleStore.t(if value == "all" then "gallery.all" else value, value),
      onClick.preventDefault --> { activeVar.set(value) },
    )
end GalleryPage
