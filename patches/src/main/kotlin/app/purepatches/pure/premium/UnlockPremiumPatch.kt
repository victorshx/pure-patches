package app.purepatches.pure.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import com.android.tools.smali.dexlib2.AccessFlags

private const val ACCESS_TYPE = "Lapp/pure/core/accessManager/model/AccessType;"

internal object FeatureAccessTypeFingerprint : Fingerprint(
    returnType = ACCESS_TYPE,
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(definingClass = ACCESS_TYPE, type = ACCESS_TYPE, name = "f")
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) }
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Treats your account as fully subscribed inside the app. Features the server " +
        "checks again on its side may still stay limited.",
    default = false
) {
    compatibleWith(COMPATIBILITY_PURE)

    execute {
        FeatureAccessTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, $ACCESS_TYPE->f:$ACCESS_TYPE
                return-object p0
            """
        )
    }
}
