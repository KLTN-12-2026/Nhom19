---
name: NexMaint Operational Intelligence
colors:
  surface: '#f8f9ff'
  surface-dim: '#cbdbf5'
  surface-bright: '#f8f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#eff4ff'
  surface-container: '#e5eeff'
  surface-container-high: '#dce9ff'
  surface-container-highest: '#d3e4fe'
  on-surface: '#0b1c30'
  on-surface-variant: '#434655'
  inverse-surface: '#213145'
  inverse-on-surface: '#eaf1ff'
  outline: '#737686'
  outline-variant: '#c3c6d7'
  surface-tint: '#0053db'
  primary: '#004ac6'
  on-primary: '#ffffff'
  primary-container: '#2563eb'
  on-primary-container: '#eeefff'
  inverse-primary: '#b4c5ff'
  secondary: '#565e74'
  on-secondary: '#ffffff'
  secondary-container: '#dae2fd'
  on-secondary-container: '#5c647a'
  tertiary: '#632ecd'
  on-tertiary: '#ffffff'
  tertiary-container: '#7d4ce7'
  on-tertiary-container: '#f6edff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dbe1ff'
  primary-fixed-dim: '#b4c5ff'
  on-primary-fixed: '#00174b'
  on-primary-fixed-variant: '#003ea8'
  secondary-fixed: '#dae2fd'
  secondary-fixed-dim: '#bec6e0'
  on-secondary-fixed: '#131b2e'
  on-secondary-fixed-variant: '#3f465c'
  tertiary-fixed: '#e9ddff'
  tertiary-fixed-dim: '#d0bcff'
  on-tertiary-fixed: '#23005c'
  on-tertiary-fixed-variant: '#5516be'
  background: '#f8f9ff'
  on-background: '#0b1c30'
  surface-variant: '#d3e4fe'
typography:
  headline-xl:
    fontFamily: Plus Jakarta Sans
    fontSize: 36px
    fontWeight: '700'
    lineHeight: 44px
    letterSpacing: -0.02em
  headline-xl-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.01em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 30px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: 0em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0em
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '600'
    lineHeight: 14px
    letterSpacing: 0.03em
  code-sm:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  gutter: 1rem
  gutter-desktop: 1.5rem
  margin: 1rem
  margin-tablet: 1.5rem
  margin-desktop: 2rem
  space-xxs: 0.125rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 0.75rem
  space-lg: 1rem
  space-xl: 1.5rem
  space-2xl: 2rem
  space-3xl: 3rem
---

## Brand & Style

This design system is engineered for mission-critical industrial execution, predictive asset maintenance, and plant-floor reliability intelligence. It addresses two distinct user archetypes: maintenance engineers and reliability directors demanding deep data density and rapid triage, and field technicians operating on ruggedized tablets needing high legibility and unambiguous state signaling.

The aesthetic philosophy balances **Precision Engineering** with **Modern Data Ergonomics**. It repudiates decorative flourishes, ungrounded floating surfaces, and low-contrast gimmicks in favor of deliberate structure, crisp delineation, and immediate optical recognition. The experience conveys uptime reliability, surgical accuracy, and authoritative control through high-contrast structural framing (deep naval slate shells anchored against luminous, sterile working canvases) and an uncompromising status language.

## Colors

The system uses a dark shell alongside an ultra-clean, high-efficiency light canvas to maximize data clarity during long operational shifts.

### Canvas & Structure
- **Sidebar & Frame Base (`#0f172a`)**: Deep structural slate providing an anchor for the platform navigation shell, reducing ambient eye fatigue.
- **Sidebar Surface High (`#1e293b`)**: Elevated navy slate for active route indicators, toolbars, and contextual utility flyouts.
- **Content Background (`#f8fafc`)**: Crisp, sterile neutral canvas ensuring high visual contrast for dense telemetry grids, schedules, and work orders.
- **Surface Crisp White (`#ffffff`)**: Dedicated foreground card and data row surface.
- **Border Subtle (`#e2e8f0`)** & **Border Strong (`#cbd5e1`)**: Structural borders framing high-density tabular viewports.

### Operational Core
- **Operational Indigo (`#2563eb`)**: Primary brand and interaction accent; represents telemetry tracking, active system commands, and focus states.
- **Deep Indigo Hover (`#1d4ed8`)**: Interactive pressed and hover states.

### Maintenance & Telemetry Status Accents
Colors are strictly semantic and convey immediate, real-world plant conditions:
- **Critical / Emergency Breakdown (`#ef4444`)**: Unplanned outages, critical asset alarms, severe vibration breaches, lockout/tagout incidents.
- **Warning / Overdue Safety (`#f59e0b`)**: Preventive maintenance (PM) past due, thermal variance alerts, approaching MTBF (Mean Time Between Failures) thresholds.
- **Active / Operational / Healthy (`#10b981`)**: Assets online, completed inspections, nominal calibration states.
- **Preventive Maintenance / AI Schedules (`#8b5cf6`)**: Machine learning-generated predictive maintenance, smart scheduling cycles, and automated work orders.
- **Diagnostic / Informational (`#0ea5e9`)**: Sensor sync states, routine telemetry updates, technician logs.

## Typography

The typography pairings decouple executive situational awareness from dense, fast data consumption:

- **Display & Headings (Plus Jakarta Sans)**: Delivers clean geometric authority for KPI scorecards, asset hierarchy headers, and plant location titles.
- **Interface, Tabular Data, & Form Labels (Inter)**: Built with tabular figures (`tnum`) enabled system-wide. Every numeric data stream—RPMs, hours run, vibration indexes, and serial identifiers—remains strictly aligned across dense table matrices.
- **Asset Identifiers, Sensor Readings, & Timestamps (JetBrains Mono)**: Employed for hardware MAC addresses, SCADA tags, P&ID asset tags (e.g., `PUMP-402-B`), and ISO 8601 timestamps.

## Layout & Spacing

The layout model is a **hybrid structural dashboard frame**: a persistent 280px operational rail paired with a 12-column fluid data grid.

### Breakpoints & Fluid Adaptation
- **Desktop (1280px and above)**: Full operational viewport. Permanent 280px left navigation rail, contextual right-hand asset telemetry inspector drawer (360px), and a 12-column main data view with `1.5rem` gutters.
- **Tablet / Ruggedized Field Displays (768px - 1279px)**: Navigation rail collapses to an 80px icon-only operational bar. Right drawer converts to an overlay sheet. Work order tables reflow into prioritized 2-column or 3-column composite cards.
- **Mobile (below 768px)**: Single-column stacked triage feed. Margins drop to `1rem`. Critical action buttons anchor to a sticky bottom thumb-zone dock.

### Data Grid Density Tiers
1. **Compact / Field Operations**: 32px table row height, `0.25rem` vertical cell padding. Optimal for live sensor feeds, active parts inventory, and alarm triage lists.
2. **Standard / Management**: 44px table row height, `0.5rem` vertical cell padding. Standard for preventive maintenance schedules, vendor profiles, and technician assignment sheets.

## Elevation & Depth

This system avoids heavy drop shadows, which impair contrast under glare in industrial terminal environments. Depth is established through **structural low-contrast outlines** and **monochrome tonal step-layering**:

- **Floor Layer (Canvas)**: `#f8fafc` serves as the base platform foundation.
- **Card & Section Base (Elevation 1)**: Flat `#ffffff` bound by a crisp, continuous 1px outline (`#e2e8f0`). No drop shadow.
- **Interactive Hover & Contextual Cards (Elevation 2)**: Maintained at `#ffffff` with a reinforced border (`#cbd5e1`) and an ultra-subtle tinted shadow: `box-shadow: 0 1px 3px 0 rgba(15, 23, 42, 0.05), 0 1px 2px -1px rgba(15, 23, 42, 0.05)`.
- **Flyout Drawers & Modal Trays (Elevation 3)**: Overlay surfaces use `#ffffff` framed by a stronger edge (`#94a3b8`) and an ambient directional shadow: `box-shadow: 0 10px 15px -3px rgba(15, 23, 42, 0.1), 0 4px 6px -4px rgba(15, 23, 42, 0.05)`.
- **Dark Navigation Bar**: Solid `#0f172a` using internal 1px boundary lines (`rgba(255, 255, 255, 0.08)`) instead of elevation drop shadows.

## Shapes

The design system enforces a **Soft Structural Geometry (`roundedness: 1`)**. 

- Core interactive controls (buttons, inputs, select fields, table action cells) feature a strict `0.25rem` (4px) corner radius. This prevents the casual consumer feel of pill shapes while avoiding the harshness of zero-radius brutalism.
- High-level containers, data table enclosures, and modal dialogs use `rounded-lg` (`0.5rem` / 8px).
- Badges and status pills deviate intentionally: status pills utilize a fully rounded capsule geometry to differentiate interactive controls from live state metadata.

## Components

### 1. Work Order Status Badges & Pills
- **Geometry**: Compact capsule (`rounded-full`), `0.125rem 0.5rem` padding, `label-sm` font.
- **States**:
  - *Critical / High Priority*: Pale red background (`#fef2f2`), solid red border (`#fecaca`), crimson text (`#b91c1c`), prefixed with a pulsing 6px `#ef4444` dot.
  - *Safety Warning / Overdue*: Amber tint (`#fffbeb`), amber border (`#fde68a`), dark amber text (`#b45309`).
  - *Active / Nominal*: Emerald tint (`#ecfdf5`), emerald border (`#a7f3d0`), emerald text (`#047857`).
  - *AI Predictive Trigger*: Violet tint (`#f5f3ff`), violet border (`#ddd6fe`), deep violet text (`#6d28d9`), featuring a spark/lightning micro-glyph.

### 2. High-Density Data Tables
- **Header**: `#f1f5f9` surface fill, uppercase `label-sm` text in `#475569`, 1px solid bottom border (`#cbd5e1`). Explicit column sort icons.
- **Rows**: Alternating subtle zebra striping optional; default is flat `#ffffff` with a 1px border (`#f1f5f9`).
- **Interactive State**: Row hover triggers an immediate tint of `#f8fafc` and exposes a sticky right-aligned quick-action toolbar (e.g., Assign Tech, Close Work Order, View Telemetry).
- **Inline Metrics**: Numeric columns right-align using `JetBrains Mono` with unit indicators (e.g., `1,420 hrs`, `64.2 psi`) dimmed in `#94a3b8`.

### 3. Action Buttons & Operational Controls
- **Primary Action**: Solid `#2563eb` fill, `#ffffff` text, 1px border in `#1d4ed8`. On hover: `#1d4ed8`. Focus: 2px ring `#2563eb` offset by 2px white.
- **Secondary (Tooling)**: `#ffffff` fill, `#0f172a` text, 1px border in `#cbd5e1`. Hover: `#f8fafc`.
- **Destructive / Emergency Stop**: `#ef4444` fill, `#ffffff` text. Hover: `#dc2626`.

### 4. Inputs & Telemetry Filters
- **Structure**: 36px height (desktop compact), `#ffffff` background, 1px solid border (`#cbd5e1`), `body-md` typography.
- **Focus**: Border shifts to `#2563eb` with a matching 1px focus shadow ring.
- **Prefix / Suffix**: Integrated equipment icons, unit tags (`bar`, `°C`, `mm/s`), or scanning triggers anchored inside the field container.

### 5. Calendar & Maintenance Schedule Matrix
- **Grid Layout**: 7-column or 30-day shift viewport bound by rigid `#e2e8f0` grid lines.
- **Time Slots**: Block segments shaded based on assignment type: AI Predictive (light purple fill with `#8b5cf6` left border), Emergency Down (solid `#ef4444`), Routine Inspection (light blue fill with `#0ea5e9` left border).
- **Unassigned Buffers**: Diagonal micro-hatching pattern (`rgba(100, 116, 139, 0.05)`) denoting technician off-shift or plant maintenance downtime windows.

### 6. Asset Hierarchy & Health Cards
- **Card Surface**: Pure white surface, 1px border (`#e2e8f0`), 16px internal padding.
- **Header Structure**: Asset naming with parent path (`Line 3 > Extruder B > Motor 01`), quick-link schematic button, and high-visibility status badge in the top right.
- **Telemetry Sparkline Slot**: Embedded 40px height canvas visualizing real-time vibration/temperature trends with color-coded baseline bounds.