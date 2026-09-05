// ============================================================================
// /order — guest order surface. Faithful port of the Nuxt pages/order.vue:
// image-forward menu with a sticky header, category nav pills, dish cards,
// and a floating cart FAB that opens the CartDrawer checkout.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import com.raquo.laminar.api.features.unitArrows
import com.raquo.airstream.core.Signal
import fulala.client.state.*
import fulala.client.components.{CartDrawer, LanguageToggle}
import fulala.shared.{DishCategory, MenuItem}

object OrderPage:
  def apply(goTracker: String => Unit): HtmlElement =
    // Load the catalog once.
    val _ = EventStream.fromValue(()).foreach(_ => Dishes.load())(unsafeWindowOwner)

    val cartOpenVar = Var(false)

    div(
      cls := "order-page",

      // --- sticky header ---
      headerTag(
        cls := "order-header",
        div(cls := "order-header-inner",
          div(cls := "order-brand",
            span(cls := "order-brand-name", "FULALA"),
            span(cls := "order-brand-sub", "Order"),
          ),
          div(cls := "order-header-actions",
            LanguageToggle(),
          ),
        ),
      ),

      // --- category nav pills ---
      child <-- Dishes.categories.signal.map { cats =>
        if cats.length <= 1 then emptyNode
        else navTag(
          cls := "category-nav",
          div(cls := "category-nav-inner",
            cats.map(c =>
              button(cls := "category-pill", c.displayName, onClick.preventDefault --> { () })
            ),
          ),
        )
      },

      // --- empty state ---
      child.maybe <-- Signal.combine(Dishes.byCategory.signal, Dishes.loaded.signal).map {
        case (groups, loaded) if loaded && groups.isEmpty =>
          Some(div(cls := "order-empty",
            div(cls := "order-empty-icon", "🍜"),
            p(cls := "muted", "No items available right now."),
          ))
        case _ => None
      },

      // --- menu sections ---
      div(cls := "order-sections",
        children <-- Dishes.byCategory.signal.map(_.filter(_.items.nonEmpty).map(renderCategory)),
      ),

      // spacer for FAB
      div(cls := "order-bottom-spacer", height := "5rem"),

      // --- floating cart FAB ---
      child.maybe <-- Cart.count.map { c =>
        if c > 0 then Some(
          button(cls := "order-cart-fab", onClick --> cartOpenVar.set(true),
            span(cls := "order-cart-count", c),
            span(cls := "order-cart-label", LocaleStore.money(Cart.subtotalNow())),
            span(cls := "order-cart-arrow", "→"),
          )
        ) else None
      },

      // --- cart drawer overlay ---
      child.maybe <-- cartOpenVar.signal.map {
        case true  => Some(CartDrawer(cartOpenVar, goTracker))
        case false => None
      },
    )

  private def renderCategory(g: DishCategory): HtmlElement =
    sectionTag(
      cls := "dish-section",
      div(cls := "dish-section-header",
        h2(cls := "dish-section-title", g.category.displayName),
        g.category.subtitle.map(s => p(cls := "dish-section-subtitle", s)),
      ),
      div(cls := "dish-grid",
        g.items.filter(_.isAvailable).map(renderItem),
      ),
    )

  private def renderItem(item: MenuItem): HtmlElement =
    div(cls := "dish-card",
      div(cls := "dish-card-info",
        div(cls := "dish-card-name",
          item.signatureEmoji.map(e => span(cls := "dish-card-emoji", s"$e ")),
          item.name,
        ),
        item.description.map(d => div(cls := "dish-card-desc", d)),
        div(cls := "dish-card-bottom",
          div(cls := "dish-card-price", LocaleStore.money(item.price)),
        ),
      ),
      button(cls := "dish-add-btn", "+",
        onClick.preventDefault --> { Cart.add(item) },
      ),
    )
end OrderPage
