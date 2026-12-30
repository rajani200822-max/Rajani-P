---
name: "Pocket Pilot — Penny Paths"
description: "A calm, trustworthy fintech design system pairing deep navy authority with emerald growth cues, pure white surfaces, and crisp tabular typography."
---

## Overview

Pocket Pilot – Penny Paths is a personal finance and student money management SaaS platform. The visual language balances **institutional fintech trust** (deep navy blue anchors, structured data tables, quiet chrome) with **approachable clarity** (emerald green growth indicators, pure white cards over soft neutral-grey canvases, and subtle blue interactive accents). Designed for students managing monthly allowances, campus expenses, and savings goals alongside a full administrative SaaS console, every surface prioritizes scannable numbers, restrained elevation, and high-contrast legibility.

## Colors

The palette anchors on **Deep Navy Blue** (`#0F2544`) for brand authority and navigation, **Emerald Green** (`#006C4A` / `#059669`) for positive cash flow, savings, and budget health, and **Subtle Blue** (`#2563EB`) for interactive focus and informational insights. Cards sit in **Pure White** (`#FFFFFF`) on a soft **Light Grey** (`#F8F9FF`) canvas.

- **Primary:** Deep Navy for primary navigation, hero anchors, and high-emphasis actions.
- **Secondary:** Emerald Green for income, savings progress, and healthy budget states.
- **Tertiary / Accent:** Subtle Blue for AI insights, links, and active chart series.
- **Semantic Status:** Emerald for positive/on-track, Amber (`#D97706`) for budget warnings, and Crimson (`#BF0715`) for overspend or destructive actions.

```yaml
colors:
  emerald-brand: "#059669"
  emerald-tint: "#ECFDF5"
  blue-accent: "#2563EB"
  blue-tint: "#EFF6FF"
  warning: "#B45309"
  on-warning: "#FFFFFF"
  warning-container: "#FEF3C7"
  on-warning-container: "#92400E"
  navy-anchor: "#0F2544"
  light:
    primary: "#001028"
    on-primary: "#FFFFFF"
    primary-container: "#0F2544"
    on-primary-container: "#D6E3FF"
    secondary: "#006C4A"
    on-secondary: "#FFFFFF"
    secondary-container: "#82F5C1"
    on-secondary-container: "#003825"
    tertiary: "#003EA8"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#DBE1FF"
    on-tertiary-container: "#00174B"
    error: "#BF0715"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000B"
    background: "#F8F9FF"
    on-background: "#0B1C30"
    surface: "#F8F9FF"
    surface-dim: "#CBDBF5"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#EFF4FF"
    surface-container: "#E5EEFF"
    surface-container-high: "#DCE9FF"
    surface-container-highest: "#D3E4FE"
    on-surface: "#0B1C30"
    surface-variant: "#E1E2EB"
    on-surface-variant: "#44474E"
    outline: "#74777E"
    outline-variant: "#C4C6CF"
    inverse-surface: "#213145"
    inverse-on-surface: "#EAF1FF"
    inverse-primary: "#B3C7EE"
  dark:
    primary: "#B3C7EE"
    on-primary: "#1C3150"
    primary-container: "#0F2544"
    on-primary-container: "#D6E3FF"
    secondary: "#68DBA9"
    on-secondary: "#003825"
    secondary-container: "#25A475"
    on-secondary-container: "#002114"
    tertiary: "#B4C5FF"
    on-tertiary: "#002A78"
    tertiary-container: "#002060"
    on-tertiary-container: "#DBE1FF"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000B"
    on-error-container: "#FFDAD6"
    background: "#031427"
    on-background: "#D3E4FE"
    surface: "#031427"
    surface-dim: "#031427"
    surface-bright: "#2A3A4F"
    surface-container-lowest: "#000F21"
    surface-container-low: "#0B1C30"
    surface-container: "#102034"
    surface-container-high: "#1B2B3F"
    surface-container-highest: "#26364A"
    on-surface: "#D3E4FE"
    surface-variant: "#44474E"
    on-surface-variant: "#C4C6CF"
    outline: "#8E9098"
    outline-variant: "#44474E"
    inverse-surface: "#D3E4FE"
    inverse-on-surface: "#213145"
    inverse-primary: "#4B5F81"
```

## Typography

**Red Hat Display** leads all display, hero, and page headlines with geometric precision. **Commissioner** serves as the high-legibility body and UI workhorse across tables, forms, and navigation. **Red Hat Mono** handles tabular currency figures, transaction amounts, account IDs, and percentage deltas so financial columns align vertically.

```yaml
typography:
  display-lg:
    fontFamily: "Red Hat Display"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 56px
    letterSpacing: -0.75px
  display-lg-mobile:
    fontFamily: "Red Hat Display"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.5px
  display-md:
    fontFamily: "Red Hat Display"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.5px
  display-md-mobile:
    fontFamily: "Red Hat Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Red Hat Display"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Red Hat Display"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Commissioner"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: 0px
  title-md:
    fontFamily: "Commissioner"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Commissioner"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-lg:
    fontFamily: "Red Hat Mono"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: -0.25px
  mono-md:
    fontFamily: "Red Hat Mono"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

Desktop and laptop views use a **persistent 240px left sidebar** paired with a **fluid 12-column main workspace** (max-width `1360px`, `24px` outer padding, `20px`/`24px` grid gaps). On mobile (`< 768px`), the sidebar collapses into a slide-over drawer and a **5-item bottom navigation bar** (`Home`, `Transactions`, `Budgets`, `Goals`, `More`) anchors primary thumb reach. Landing pages use a centered `1200px` container with generous `48px`–`64px` vertical section rhythm.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 48px
  page-margin: 24px
```

## Elevation & Depth

Cards rely on **tonal surface contrast** (pure white `#FFFFFF` over `#F8F9FF` canvas) paired with **crisp 1px hairline borders** (`outline-variant` at low opacity) and **soft, diffused ambient shadows** (`0 1px 3px rgba(15, 37, 68, 0.04), 0 8px 24px rgba(15, 37, 68, 0.04)`). Interactive hover states gently lift borders without heavy drop shadows or glassmorphism.

## Shapes

Generous, modern fintech corner radii soften dense financial data without feeling toy-like: `16px` (`lg`) for dashboard cards, `12px` (`md`) for modals and inner panels, `8px` (`DEFAULT`) for buttons and form inputs, and `9999px` (`full`) for status pills, avatars, and progress tracks.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp, calm, and purposeful. Button and row hover transitions settle in `120ms`, while drawers, modals, and chart reveals decelerate smoothly over `220ms`. Respect `prefers-reduced-motion` and animate only `transform`, `opacity`, and color properties.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Clear, encouraging, and financially grounded — never preachy or slang-heavy. Example: *"You're at 77% of your ₹6,000 monthly budget with ₹1,391 remaining."*
- **Capitalisation:** Sentence case for headings, labels, and button copy; Title Case for proper product names (`Pocket Pilot`, `Penny Paths`, `PocketPilot AI`).
- **Terminology:** Use *Available balance*, *Income*, *Expenses*, *Savings*, *Budgets*, and *Transactions* consistently across user and admin views.
- **Button and action labels:** Action-oriented verb phrases (`Add transaction`, `Export CSV`, `Set monthly limit`, `Create goal`).
- **Numbers & dates:** Always pair currency symbols (`₹` default, user-configurable) with `tabular-nums`, commas for thousands (`₹3,891`), and `YYYY-MM-DD` or `Dec 30, 2026` date formats.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
