// ============================================================================
// TV signage render — full-screen panel surface. Faithful port of the Nuxt
// pages/[slug].vue: live canvas (deferred → null), composed section page, or
// standby when the display is toggled off. Includes a live clock.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import fulala.client.state.{TvStore, LocaleStore}
import org.scalajs.dom

object TvScreenPage:
  def apply(slug: String): HtmlElement =
    val _ = EventStream.fromValue(()).foreach(_ => TvStore.load(slug))(unsafeWindowOwner)

    // Live clock (mirrors Nuxt setInterval 1s tick, cs-CZ format).
    val clockVar = Var("")
    val ticker = dom.window.setInterval(() =>
      val now = new js.Date()
      clockVar.set(now.toLocaleTimeString("cs-CZ",
        js.Dynamic.literal(hour = "numeric", minute = "2-digit", hour12 = false).asInstanceOf[js.Object])
    ), 1000)

    div(
      cls := "tv-rotation-wrapper",
      child <-- TvStore.data.map {
        case None =>
          div(cls := "tv-portrait-page", div(cls := "tv-standby",
            div(cls := "tv-standby-logo", "FULALA"), div(cls := "tv-standby-name", "FULALA.CZ")))
        case Some(tv) if !tv.displayActive =>
          div(cls := "tv-portrait-page",
            div(cls := "tv-standby",
              div(cls := "tv-standby-logo", "FULALA"),
              div(cls := "tv-standby-name", "FULALA.CZ"),
            ),
          )
        case Some(tv) =>
          div(cls := "tv-portrait-page",
            headerTag(cls := "tv-header",
              div(cls := "tv-header-left",
                span(cls := "tv-logo", "FULALA"),
                span(cls := "tv-greeting", tv.screen.title),
              ),
              div(cls := "tv-clock", child.text <-- clockVar.signal),
            ),
            mainTag(cls := "tv-content",
              tv.sections.filter(s => s.config.get("type").contains("menu-category") && s.items.nonEmpty).map { s =>
                val title = s.config.getOrElse("title", "")
                div(cls := "tv-section",
                  h2(cls := "tv-section-title", title),
                  tv.screen.subtitle.map(sub => p(cls := "tv-section-subtitle", sub)),
                  div(cls := "tv-items",
                    s.items.map { item =>
                      div(cls := "tv-item",
                        div(cls := "tv-item-info",
                          span(cls := "tv-item-name", item.name),
                          item.nameLocal.map(n => span(cls := "tv-item-local", n)),
                        ),
                        span(cls := "tv-item-price", LocaleStore.money(item.price)),
                      )
                    },
                  ),
                )
              },
            ),
            footerTag(cls := "tv-footer",
              span("fulala.cz"),
              tv.screen.subtitle.map(sub => span(sub)),
            ),
          )
      },
    )
end TvScreenPage
