// ============================================================================
// Home (fulala.cz) — single-viewport poster: logo, tagline, CTAs, proof points.
// Faithful port of the Nuxt pages/index.vue.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import fulala.client.{Router, Page}
import fulala.client.state.LocaleStore

object HomePage:
  def apply(): HtmlElement =
    val features = List(
      ("🥟", "home.featureHandmadeTitle"),
      ("🔥", "home.featureFreshTitle"),
      ("❤️", "home.featureLoveTitle"),
    )

    sectionTag(
      cls := "home-section",
      // main composition
      div(cls := "home-hero",
        img(src := "/assets/logo-horizontal.jpg", alt := "FULALA", cls := "home-mark"),
        h1(cls := "home-title",
          span(cls := "home-line1", child.text <-- LocaleStore.t("home.heroTagline1", "Old School")),
          br(),
          span(cls := "home-line2", child.text <-- LocaleStore.t("home.heroTagline2", "New Soul")),
        ),
        p(cls := "home-sub", child.text <-- LocaleStore.t("home.heroDescription", "")),
        div(cls := "home-actions",
          a(cls := "btn-primary home-btn", href := "#/menu",
            child.text <-- LocaleStore.t("home.viewMenu", "View Menu")),
          a(cls := "btn-secondary home-btn", href := "#/story",
            child.text <-- LocaleStore.t("home.ourStory", "Our Story")),
        ),
      ),
      // proof points
      div(cls := "home-features",
        features.map { case (icon, key) =>
          div(cls := "home-feature",
            span(cls := "home-feature-icon", icon),
            span(cls := "home-feature-label", child.text <-- LocaleStore.t(key, key)),
          )
        },
      ),
    )
end HomePage
