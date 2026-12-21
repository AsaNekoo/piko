/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.customlinks

import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringsOption
import app.morphe.util.asSequence
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val REDIRECT_ACTIVITY = "app.morphe.extension.newx.misc.CustomLinkRedirectActivity"
private const val TARGET_ACTIVITY_META_DATA = "piko.custom_links.target_activity"
private const val VIEW_ACTION = "android.intent.action.VIEW"
private val OFFICIAL_HOSTS = setOf("x.com", "twitter.com", "mobile.x.com", "mobile.twitter.com", "www.x.com", "www.twitter.com")

private val DEFAULT_HOSTS =
    listOf(
        "vxtwitter.com",
        "fixvx.com",
        "fxtwitter.com",
        "fixupx.com",
        "twittpr.com",
        "xcancel.com",
    )

// Some of these are absolutely unhinged, but it's all the more reason to skip opening them in a browser.
private val UNOFFICIAL_INSTANCE_HOSTS =
    listOf(
        "hitlerx.com",
        "girlcockx.com",
        "stupidpenisx.com",
        "cunnyx.com",
        "autistic.kids",
        "gockx.com",
        "yiffx.com",
        "mpregx.com",
        "skibidix.com",
        "girthyx.com",
        "hotyurisex.com",
    )

@Suppress("unused")
val newXHandleCustomLinksPatch =
    patch(
        name = "NewX: Handle custom twitter links",
        description =
            "Adds support for opening custom twitter links such as vxtwitter, fxtwitter, and fixupx within the app. " +
                "These will have to be manually enabled under the \"Open by default\" section in the app info!",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        val customLinkHosts by stringsOption(
            key = "customLinkHosts",
            title = "Custom sharing domains",
            description = "The custom sharing domains to register to be opened in X",
            required = true,
            default = DEFAULT_HOSTS,
        )
        val unofficialInstanceLinks by booleanOption(
            key = "unofficialInstanceLinks",
            default = false,
            title = "Include unofficial vxtwitter/fxtwitter instance links",
            description = "Links might look unhinged/NSFW",
        )

        execute {
            val hosts =
                (customLinkHosts.orEmpty() + if (unofficialInstanceLinks == true) UNOFFICIAL_INSTANCE_HOSTS else emptyList())
                    .map { it.trim().removePrefix("https://").removePrefix("http://").trimEnd('/').lowercase() }
                    .filter { it.isNotEmpty() && it !in OFFICIAL_HOSTS }
                    .distinct()

            if (hosts.isEmpty()) throw PatchException("No custom link hosts were given")

            document("AndroidManifest.xml").use { document ->
                val manifest = document.documentElement
                val packageName = manifest.getAttribute("package")
                val application =
                    manifest.getElementsByTagName("application").item(0) as? Element
                        ?: throw PatchException("Unable to find the application element in AndroidManifest")

                val targetActivity =
                    findOfficialLinkActivity(application, packageName)
                        ?: throw PatchException("Unable to find the activity that opens x.com links in AndroidManifest")

                application.appendChild(
                    document.element("activity") {
                        setAttribute("android:name", REDIRECT_ACTIVITY)
                        setAttribute("android:exported", "true")
                        setAttribute("android:excludeFromRecents", "true")
                        setAttribute("android:noHistory", "true")
                        setAttribute("android:theme", "@android:style/Theme.NoDisplay")

                        appendChild(
                            document.element("meta-data") {
                                setAttribute("android:name", TARGET_ACTIVITY_META_DATA)
                                setAttribute("android:value", targetActivity)
                            },
                        )

                        appendChild(
                            document.element("intent-filter") {
                                setAttribute("android:autoVerify", "false")
                                appendChild(document.element("action") { setAttribute("android:name", VIEW_ACTION) })
                                appendChild(
                                    document.element("category") {
                                        setAttribute("android:name", "android.intent.category.DEFAULT")
                                    },
                                )
                                appendChild(
                                    document.element("category") {
                                        setAttribute("android:name", "android.intent.category.BROWSABLE")
                                    },
                                )
                                appendChild(document.element("data") { setAttribute("android:scheme", "http") })
                                appendChild(document.element("data") { setAttribute("android:scheme", "https") })
                                appendChild(document.element("data") { setAttribute("android:pathPattern", "/..*") })
                                for (host in hosts) {
                                    appendChild(document.element("data") { setAttribute("android:host", host) })
                                    appendChild(document.element("data") { setAttribute("android:host", "*.$host") })
                                }
                            },
                        )
                    },
                )
            }
        }
    }

private fun Document.element(
    tag: String,
    block: Element.() -> Unit,
): Element = createElement(tag).apply(block)

/**
 * Finds the activity (or alias) that the stock app registers for https://x.com links, so the
 * patch does not depend on the deep link activity's class name across releases.
 */
private fun findOfficialLinkActivity(
    application: Element,
    packageName: String,
): String? {
    val candidates =
        sequenceOf("activity", "activity-alias")
            .flatMap { tag -> application.getElementsByTagName(tag).asSequence().map { it as Element } }
            .filter { it.parentNode == application }
            .filter { component ->
                component.getElementsByTagName("intent-filter").asSequence().map { it as Element }.any { filter ->
                    val actions =
                        filter.getElementsByTagName("action").asSequence().map {
                            (it as Element).getAttribute("android:name")
                        }
                    val hosts =
                        filter.getElementsByTagName("data").asSequence().map {
                            (it as Element).getAttribute("android:host")
                        }
                    VIEW_ACTION in actions && hosts.any { it == "x.com" || it == "twitter.com" }
                }
            }.toList()

    // Prefer the legacy URL interpreter if it is still present, otherwise the first matching component.
    val component =
        candidates.firstOrNull { it.getAttribute("android:name").endsWith("UrlInterpreterActivity") }
            ?: candidates.firstOrNull()
            ?: return null

    val name = component.getAttribute("android:name")
    return if (name.startsWith(".")) packageName + name else name
}
