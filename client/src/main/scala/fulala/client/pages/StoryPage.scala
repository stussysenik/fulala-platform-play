// ============================================================================
// Our Story (fulala.cz/story) — scannable 2x2 card grid + CTA, one viewport.
// Faithful port of the Nuxt pages/story.vue.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L._
import fulala.client.state.LocaleStore

object StoryPage:
  private case class StoryCard(emoji: String, titleKey: String, contentKey: String)

  def apply(): HtmlElement =
    val cards = List(
      StoryCard("🥟", "story.introTitle", "story.introContent"),
      StoryCard("🏠", "story.originTitle", "story.originContent"),
      StoryCard("🐯", "story.mascotTitle", "story.mascotContent"),
      StoryCard("❤️", "story.valuesTitle", "story.valuesContent"),
    )

    div(cls := "story-page",
      // header
      headerTag(cls := "story-header",
        h1(cls := "story-title", child.text <-- LocaleStore.t("story.title", "Our Story")),
        p(cls := "story-sub", child.text <-- LocaleStore.t("story.subtitle", "")),
      ),
      // 2x2 card grid
      div(cls := "story-grid",
        cards.map { c =>
          div(cls := "story-card",
            div(cls := "story-card-head",
              span(cls := "story-emoji", c.emoji),
              h2(cls := "story-card-title", child.text <-- LocaleStore.t(c.titleKey, c.titleKey)),
            ),
            p(cls := "story-card-body", child.text <-- LocaleStore.t(c.contentKey, c.contentKey)),
          )
        },
      ),
      // CTA
      div(cls := "story-cta",
        h3(cls := "story-cta-title", child.text <-- LocaleStore.t("story.ctaTitle", "")),
        p(cls := "story-cta-body", child.text <-- LocaleStore.t("story.ctaContent", "")),
        div(cls := "story-cta-actions",
          a(cls := "btn-primary", href := "#/menu", child.text <-- LocaleStore.t("home.viewMenu", "View Menu")),
          a(cls := "btn-secondary", href := "#/contact", child.text <-- LocaleStore.t("contact.title", "Contact")),
        ),
      ),
    )
end StoryPage
