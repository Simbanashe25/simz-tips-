# PitchPulse Design System (`DESIGN.md`)

Extracted directly from the four reference UI screenshots to establish a consistent, crisp, light-first editorial soccer results and predictions experience.

## 1. Visual Philosophy & Mood
- **Ultra-clean Swiss sports editorial**: Generous white space, crisp hairline dividers (`#EEF0F2`), flat soft-gray canvas (`#F3F4F6`), and elevated pure-white cards (`#FFFFFF`).
- **Sharp emerald signature accent**: Mint/emerald green (`#1DB489`) reserved exclusively for active navigation state, live match indicators, directional links (`Full table >`, `Full overview >`, `Full stats >`), upward table movement, and winning/dominant stat bars.
- **High-impact prediction moments**: Full-bleed rounded photo banners tinted in the home club's primary color (e.g., Liverpool crimson `#A8241E`, Chelsea royal `#1D4ED8`, Man City sky `#0284C7`, Arsenal red `#C81E1E`) with crisp translucent white circular vote gauges.

## 2. Color Palette

| Token | Hex | Usage |
| --- | --- | --- |
| `EmeraldPrimary` | `#1DB489` | Active nav icon/label, live arc & dot, action links (`Full table >`), stat winner fill, table rank up chevron |
| `EmeraldSoft` | `#E6F7F2` | Subtle active chip/badge tint |
| `SurfaceCanvas` | `#F3F4F6` | Main scrollable background behind grouped white cards |
| `SurfaceCard` | `#FFFFFF` | Match row blocks, top bar, bottom bar, stat cards, table surface |
| `DividerHairline` | `#EEF0F2` | 1dp separators between match rows, table rows, and card headers |
| `TextPrimary` | `#14171A` | Page titles, live team names, scores, section headings |
| `TextSecondary` | `#53606B` | Regular finished/upcoming team names, table values, venue names |
| `TextMuted` | `#9AA4AE` | Inactive nav icons/labels, finished badge fill text, timestamps, colon separators, assist subtitles |
| `PillBackground` | `#F5F6F8` | Finished score pill background |
| `PillOutline` | `#E4E7EB` | Upcoming kickoff time pill border |
| `StatusFinishedBg` | `#CFD4D9` | Centered `Finished` pill on Match Detail header card |
| `TrendDown` | `#E05252` | Red downward rank indicator in League Table |
| `PremierPurple` | `#3D195B` | Premier League crest accent |
| `SerieABlue` | `#0052A5` | Serie A crest accent |
| `LaLigaCoral` | `#FF4B44` | La Liga crest accent |

## 3. Typography (`Plus Jakarta Sans`)
Bundled locally as `res/font/plus_jakarta_sans.ttf`. All numerals use tabular lining alignment (`fontFeatureSettings = "tnum"`) in score pills, timers, and standings tables so columns never jitter.

| Role | Size / Weight | Usage |
| --- | --- | --- |
| `headlineLarge` | `28.sp` / Bold | Top bar screen title (`Today`, `Home`, `Transfers`, `Favorites`, `Profile`) |
| `headlineMedium` | `22.sp` / Bold | Date group headers (`5th December, Thursday`), Match Detail score (`1 : 2` at `34.sp`) |
| `titleMedium` | `17.sp` / Bold | Section headings (`Overview`, `Match Stats`, `Squads ratings`, `Table`) & top bar detail titles |
| `titleSmall` | `14.sp` / SemiBold | League tour headers (`BPL, 15th tour`), Live team names, Prediction CTA title |
| `bodyMedium` | `14.sp` / Regular–Medium | Finished/upcoming team names, table rows, goal event scorers |
| `labelMedium` | `13.sp` / SemiBold | Action links (`Full table >`, `Full overview >`, `Full stats >`), vote percentages |
| `labelSmall` | `11.sp` / Medium | Bottom navigation labels, assists subtitles, stadium & round metadata |

## 4. Layout & Component Specs

### 4.1 Top App Bar
- Pure white `#FFFFFF` with `WindowInsets.statusBars` padding.
- Primary tabs: large left-aligned title (`28.sp` Bold) + right search icon (`48.dp` touch target).
- Detail/Table screens: back arrow (`<-`), centered title (`17.sp` SemiBold/Bold), right action icons (Share / Sort / Calendar).

### 4.2 Bottom Navigation Bar
- 5 fixed tabs: **Home**, **Results**, **Transfers**, **Favorites**, **Profile**.
- Pure white `#FFFFFF` background with subtle `1.dp` top divider (`#EEF0F2`) and `WindowInsets.navigationBars` padding.
- Active icon & label in `#1DB489`; inactive in `#9AA4AE`. Crisp thin-line outlined icons.

### 4.3 Match Feed Row (Results Screen)
- Full-width pure white band separated by `1.dp` hairline divider (`#EEF0F2`).
- Horizontal layout: `Home Name` (weight 1f, end-aligned near crest) → `Crest (28.dp)` → `Center Pill (68.dp × 32.dp)` → `Crest (28.dp)` → `Away Name` (weight 1f, start-aligned).
- **Finished**: `#F5F6F8` rounded pill (`16.dp`), dark score digits with muted gray colon.
- **Upcoming**: `#FFFFFF` pill with `1.dp` `#E4E7EB` stroke, kickoff time (`22:30`).
- **Live**: Bold team names & score, animated emerald progress arc sweeping along top-left & bottom-left of the rounded pill with a small pulsing emerald dot at top-center representing match minute progress (`elapsed / 90`).

### 4.4 Match Detail Header Card
- `16.dp` horizontal screen margin, pure white `RoundedCornerShape(16.dp)` with soft subtle elevation (`2.dp`).
- Top meta row: league badge + `BPL, 16th tour` on left, stadium (`Etihad`) on right, followed by `1.dp` hairline divider.
- Center scoreline: `Crest (54.dp)` + name below | `1 : 2` (`34.sp` Bold) or `14th December` / `15:30` | `Crest (54.dp)` + name below.
- Footer rule: thin horizontal line broken by a centered pill (`Finished` in `#CFD4D9`, `LIVE 67'` in `#1DB489`, or `Upcoming` in `#E6F7F2`).

### 4.5 "Who Will Win?" Prediction Banner Card
- Sits directly beneath the Match Detail Header Card on upcoming/live matches (and featured on Home).
- Full-bleed rounded rectangle (`RoundedCornerShape(14.dp)`), `156.dp` height, monochrome celebration photo (`img_prediction_stadium`) overlaid with a rich home-team color wash (`82%–88%` opacity linear gradient).
- Centered white title **`Who will win?`**.
- 3 interactive circular ring vote buttons (`62.dp` ring):
  - **Unselected**: translucent white ring track with solid white progress arc representing percentage share, crisp white percentage text inside, team/Draw label below.
  - **Selected (voted)**: solid pure white circle fill, dark tinted bold percentage text inside, bright white arc accent, bold white label below.
- Tapping toggles/switches the user's pick with spring/tween animated arc sweep and recalculates community vote percentages live.

### 4.6 Match Stats Cards
- Horizontal `LazyRow` of rounded white cards (`RoundedCornerShape(12.dp)`), `16.dp` inner padding, `12.dp` spacing.
- **Ball Possession**: dual circular ring gauges enclosing each club crest (`72%` emerald left, `vs`, `28%` dark right).
- **Bar Comparison Cards** (Total Shots, Shots on Target, Corners, xG, Fouls): club crest paired with thick pill-shaped horizontal bar (`#1DB489` for higher value, `#F3F4F6` with dark numeric label for lower).

### 4.7 League Table
- Pure white full-width surface with crisp tabular columns: `Nº` (`42.dp` incl. trend chevron), `Team` (weight 1f with `24.dp` crest), `M`, `W/D/L`, `GD`, `Pts`.
- Header row in `12.sp` SemiBold `#14171A`, rows in `13.sp` Regular `#53606B` with `#14171A` bold points.
- Subtle `1.dp` `#EEF0F2` row dividers. Tapping a column filter cycles Full / Home / Away / Form views.

## 5. Data & API Integration Architecture
All UI screens consume immutable state flows from `PitchPulseViewModel`, which delegates to the `SoccerRepository` interface:
- Current implementation: `MockSoccerRepository` (rich European league fixtures, live matches, finished games with timelines & stats, standings, transfers, user favorites, and interactive prediction voting).
- Future API swap: implement `RemoteSoccerRepository` backed by Retrofit/Moshi (already included in Gradle) and swap the single provider in `MainActivity` / `AppContainer`.
