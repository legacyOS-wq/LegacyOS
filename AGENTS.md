# LEGACY OS engineering instructions

These rules apply to every change in this repository.

## Product standard

LEGACY OS is a distinct software product. Do not produce generic AI-style code, template screens, boilerplate features, or filler content. Implement only behaviour that has a clear user or system purpose.

## Code requirements

- Read the existing implementation and its callers before changing a file.
- Preserve working behaviour. Make focused changes and avoid unrelated rewrites.
- Use names that describe the actual domain and behaviour. Avoid vague names such as `data`, `manager`, `helper`, or `utils` when a precise name is available.
- Do not add placeholder implementations, fake data, fabricated status values, mock activity in production code, dead controls, or buttons without real actions.
- Do not add TODO/FIXME comments unless they describe a specific, accepted follow-up with enough context to act on.
- Do not add comments that merely repeat what the code already says. Explain only non-obvious decisions and platform constraints.
- Avoid unnecessary abstractions, duplicate state, speculative frameworks, and dependencies that do not solve a demonstrated need.
- Follow the project's existing Kotlin, Jetpack Compose, Android, and Gradle conventions. Do not change toolchain versions without a compatibility reason and a verified build.
- Handle Android permissions and protected settings through supported platform APIs. Never pretend an action succeeded when Android has not confirmed it.
- Keep YOUR SPACE, LEGACY MUSIC, and other products independent. Do not import their code, data, credentials, or runtime dependencies.

## Interface requirements

- Design for actual tasks and the target device, not for screenshots or decorative novelty.
- Do not use generic dashboard layouts, repetitive cards, stock imagery, fake metrics, lorem ipsum, or invented notifications.
- Every control must work and every displayed state must come from a real source or be clearly identified as unavailable.
- Maintain consistent typography, spacing, iconography, contrast, touch targets, and motion.
- Do not add glow, neon, gradients, or animation unless they serve a clear interaction or information purpose.
- Check accessibility and small-screen behaviour.

## Verification

- Build and run relevant tests after code changes where tooling permits.
- Report the exact build result. A successful compile does not prove device behaviour or visual quality.
- Do not claim a feature is complete until its behaviour has been verified on a suitable emulator or physical device.
- Record platform limitations honestly. Never claim security, privacy, encryption, or firmware compatibility without evidence.
