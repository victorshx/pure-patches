package app.purepatches.pure.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.patch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE

internal object CheckAppUpdateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        newInstance("Lcom/soulplatform/platformservice/misc/AppUpdateCheckerImpl\$checkAndShowAppUpdate\$1;")
    )
)

@Suppress("unused")
val disableUpdatePromptPatch = patch(
    name = "Disable update prompt",
    description = "Hides the in-app prompt to install a newer version from Google Play.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    execute {
        CheckAppUpdateFingerprint.method.addInstruction(0, "return-void")
    }
}
