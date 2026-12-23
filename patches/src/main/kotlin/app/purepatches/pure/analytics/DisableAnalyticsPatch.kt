package app.purepatches.pure.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val manifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false"
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops usage tracking, advertising attribution and crash reports. " +
        "Links that open the app through an advertising campaign no longer work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    execute {
        TrackerListFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """
        )

        AmplitudeEventFingerprint.method.addInstruction(0, "return-void")

        EventStoreFingerprint.let {
            val unit = it.method.getInstruction<ReferenceInstruction>(it.instructionMatches.last().index).reference
            it.method.addInstructions(
                0,
                """
                    sget-object v0, $unit
                    return-object v0
                """
            )
        }

        AppsFlyerStartFingerprint.let {
            it.method.replaceInstruction(it.instructionMatches.first().index, "nop")
        }

        SentryConfigurationFingerprint.let {
            val index = it.instructionMatches.first().index
            val dsnRegister = it.method.getInstruction<FiveRegisterInstruction>(index).registerD
            it.method.addInstruction(index, "const-string v$dsnRegister, \"\"")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            manifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }
        }
    }
}
