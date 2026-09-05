// ============================================================================
// /menu — guest display menu, VIEW ONLY. Visual-first: photos + grid layout.
// Faithful port of the Nuxt pages/menu.vue. No cart (ordering is via /order).
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import fulala.client.state.{Dishes, LocaleStore}
import fulala.shared.{DishCategory, MenuItem}

object MenuDisplayPage:
  def apply(): HtmlElement =
    val _ = EventStream.fromValue(()).foreach(_ => Dishes.load())(unsafeWindowOwner)

    div(cls := "menu-display-page",

      // empty state
      child.maybe <-- Signal.combine(Dishes.byCategory.signal, Dishes.loaded.signal).map {
        case (groups, loaded) if loaded && groups.isEmpty =>
          Some(div(cls := "menu-display-empty",
            div(cls := "menu-display-empty-icon", "🍜"),
            p(cls := "muted", "No items available right now."),
          ))
        case _ => None
      },

      // categories
      div(cls := "menu-display-sections",
        children <-- Dishes.byCategory.signal.map(_.filter(_.items.nonEmpty).map(renderCategory)),
      ),
    )

  private def renderCategory(g: DishCategory): HtmlElement =
    sectionTag(
      cls := "menu-display-section",
      div(cls := "menu-display-section-head",
        h2(cls := "menu-display-section-title", g.category.displayName),
        g.category.subtitle.map(s => p(cls := "menu-display-section-sub", s)),
      ),
      div(cls := "menu-display-grid",
        g.items.filter(_.isAvailable).map(renderItem),
      ),
    )

  private def renderItem(item: MenuItem): HtmlElement =
    div(cls := "menu-display-card",
      item.imageUrl.map(url => div(cls := "menu-display-card-img-wrap",
        img(src := url, alt := item.name, cls := "menu-display-card-img"))),
      div(cls := "menu-display-card-info",
        div(cls := "menu-display-card-name",
          item.signatureEmoji.map(e => span(cls := "menu-display-card-emoji", s"$e ")),
          item.name,
        ),
        item.description.map(d => div(cls := "menu-display-card-desc", d)),
        div(cls := "menu-display-card-bottom",
          div(cls := "menu-display-card-price", LocaleStore.money(item.price)),
        ),
      ),
    )
end MenuDisplayPage
