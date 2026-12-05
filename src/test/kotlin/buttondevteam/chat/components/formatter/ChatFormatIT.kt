package buttondevteam.chat.components.formatter

import buttondevteam.chat.ChatPlayer
import buttondevteam.chat.ChatUtils
import buttondevteam.chat.ObjectTestRunner
import buttondevteam.chat.PluginMain
import buttondevteam.chat.commands.ucmds.admin.DebugCommand
import buttondevteam.chat.components.formatter.formatting.ChatFormatter
import buttondevteam.chat.components.formatter.formatting.FormatSettings
import buttondevteam.core.MainPlugin
import buttondevteam.core.component.channel.Channel
import buttondevteam.lib.ChromaUtils
import buttondevteam.lib.player.ChromaGamerBase
import buttondevteam.lib.test.TestPermissions
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor.WHITE
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import org.mockbukkit.mockbukkit.MockBukkit
import kotlin.uuid.Uuid

@RunWith(ObjectTestRunner::class)
class ChatFormatIT(private val sender: ChromaGamerBase, private val message: String, expected: String) {
    private val expectedComponent: Component = MiniMessage.miniMessage().deserialize(expected)
    private var rainbowMode = false

    private fun setRainbowMode(): ChatFormatIT {
        rainbowMode = true
        return this
    }

    @Test
    fun testMessage() {
        println("Testing: $message")
        val cfs = ChatProcessing.addFormatters({ true }, null)
        val chid = ChatProcessing.getChannelID(Channel.globalChat, ChatUtils.MCORIGIN)
        if (rainbowMode) ChatProcessing.createRPC(WHITE, cfs)
        val tp = ChatProcessing.createEmptyMessageLine(sender, message, null, chid, ChatUtils.MCORIGIN)
        ChatFormatter.Combine(cfs, message, tp, null, FormatSettings(color = WHITE))
        val expectedtp = ChatProcessing.createEmptyMessageLine(sender, message, null, chid, ChatUtils.MCORIGIN)
        val expectedcomp = if (expectedComponent.color() == null) expectedComponent.color(WHITE) else expectedComponent
        expectedtp.append(expectedcomp)
        val json = JSONComponentSerializer.json()
        Assert.assertEquals(json.serialize(expectedtp.build()), json.serialize(tp.build()))
    }

    companion object {
        @JvmStatic
        @ObjectTestRunner.Objects
        fun data(): MutableList<Any> {
            MockBukkit.mock()
            ChromaUtils.isTest = true
            MockBukkit.load(MainPlugin::class.java)
            val sender = ChromaGamerBase.getUser(Uuid.random().toString(), ChatPlayer::class.java)
            DebugCommand.DebugMode = true
            PluginMain.permission = TestPermissions()

            val list = mutableListOf<Any>()

            list.add(ChatFormatIT(sender, "*test*", "<i>test</i>"))
            list.add(ChatFormatIT(sender, "**test**", "<b>test</b>"))
            list.add(ChatFormatIT(sender, "***test***", "<b><i>test</i></b>"))
            list.add(ChatFormatIT(sender, "***__test__***", "<b><i><u>test</u></i></b>"))
            list.add(ChatFormatIT(sender, "***__~~test~~__***", "<b><i><u><st>test</st></u></i></b>"))
            list.add(ChatFormatIT(sender, "¯\\\\\\_(ツ)\\_/¯", "¯\\_(ツ)_/¯"))
            list.add(
                ChatFormatIT(
                    sender,
                    "https://google.hu/",
                    getClickableLink("https://google.hu/", "https://google.hu/")
                )
            )
            list.add(ChatFormatIT(sender, "*test", "*test"))
            list.add(ChatFormatIT(sender, "**test*", "**test*"))
            list.add(ChatFormatIT(sender, "***test", "***test"))
            list.add(ChatFormatIT(sender, "Koiiev", "<aqua>Koiiev</aqua>"))
            list.add(ChatFormatIT(sender, "norbipeti", "<aqua>NorbiPeti</aqua>"))
            list.add(ChatFormatIT(sender, "Arsen_Derby_FTW", "<aqua>Arsen_Derby_FTW</aqua>"))
            list.add(ChatFormatIT(sender, "carrot_lynx", "<aqua>carrot_lynx</aqua>"))
            list.add(ChatFormatIT(sender, "*carrot_lynx*", "<i><aqua>carrot_lynx</aqua></i>"))
            list.add(
                ChatFormatIT(
                    sender,
                    "https://norbipeti.github.io/",
                    getClickableLink("https://norbipeti.github.io/", "https://norbipeti.github.io/")
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "*https://norbipeti.github.io/ heh*",
                    "<i>" + getClickableLink(
                        "https://norbipeti.github.io/",
                        "https://norbipeti.github.io/"
                    ) + " heh</i>"
                )
            )
            /*list.add(ChatFormatIT(sender, "*test _test_ test*", Component.text("test test test").decorate(ITALIC).color(
                WHITE
            )))
            list.add(
                ChatFormatIT(
                    sender,
                    "*test __test__ test*",
                    Component.text("test ").decorate(ITALIC).color(WHITE),
                    Component.text("test").decorate(ITALIC).decorate(UNDERLINED).color(WHITE),
                    Component.text(" test").decorate(ITALIC).color(WHITE)
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "**test __test__ test**",
                    Component.text("test ").decorate(BOLD).color(WHITE),
                    Component.text("test").decorate(BOLD).decorate(UNDERLINED).color(WHITE),
                    Component.text(" test").decorate(BOLD).color(WHITE)
                )
            )
            list.add(
                ChatFormatIT(
                    sender, "**test _test_ test**", Component.text("test ").decorate(BOLD).color(WHITE),
                    Component.text("test").decorate(ITALIC).decorate(BOLD).color(WHITE), Component.text(" test").decorate(BOLD).color(
                        WHITE
                    )
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "https://norbipeti.github.io/test?test&test#test",
                    Component.text("https://norbipeti.github.io/test?test&test#test")
                        .color(WHITE).decorate(UNDERLINED)
                        .hoverEvent(hoverEvent(SHOW_TEXT, Component.text("Click to open").color(NamedTextColor.BLUE)))
                        .clickEvent(clickEvent(OPEN_URL, "https://norbipeti.github.io/test?test&test#test"))
                )
            )
            list.add(
                ChatFormatIT(
                    sender, "[hmm](https://norbipeti.github.io/test)", Component.text("hmm")
                        .color(WHITE).decorate(UNDERLINED)
                        .hoverEvent(hoverEvent(SHOW_TEXT, Component.text("Click to open").color(NamedTextColor.BLUE)))
                        .clickEvent(clickEvent(OPEN_URL, "https://norbipeti.github.io/test"))
                )
            )
            val space: Unit /* TODO: class org.jetbrains.kotlin.j2k.types.JKJavaNullPrimitiveType */? =
                Component.text(" ").color(WHITE)
            list.add(
                ChatFormatIT(
                    sender, "A rainbow text for testing. O", Component.text("A").color(NamedTextColor.RED),
                    space, Component.text("rainbow").color(NamedTextColor.GOLD), space, Component.text("text").color(NamedTextColor.YELLOW),
                    space, Component.text("for").color(NamedTextColor.GREEN), space, Component.text("testing.").color(NamedTextColor.BLUE),
                    space, Component.text("O").color(NamedTextColor.DARK_PURPLE)
                ).setRainbowMode()
            )
            list.add(
                ChatFormatIT(
                    sender, "***test*** test", Component.text("test").color(WHITE)
                        .decorate(ITALIC).decorate(BOLD), Component.text(" test").color(WHITE)
                )
            )
            list.add(ChatFormatIT(sender, ">test message\nheh", Component.text(">test message\nheh").color(NamedTextColor.GREEN)))
            list.add(
                ChatFormatIT(
                    sender,
                    ">A rainbow greentext for testing.",
                    Component.text(">A rainbow greentext for testing.").color(NamedTextColor.GREEN)
                )
            )
            list.add(ChatFormatIT(sender, "[here's a link]()", Component.text("[here's a link]()").color(WHITE)))
            list.add(ChatFormatIT(sender, "[](fakelink)", Component.text("[](fakelink)").color(WHITE)))
            list.add(
                ChatFormatIT(
                    sender, "||this is a spoiler||", Component.text("this is a spoiler").color(WHITE)
                        .decorate(OBFUSCATED).hoverEvent(hoverEvent(SHOW_TEXT, Component.text("this is a spoiler")))
                )
            )
            val whiteBoldItalic: java.util.function.Function<kotlin.String?, TextComponent?> =
                java.util.function.Function { text: kotlin.String? ->
                    Component.text(text).color(WHITE).decorate(BOLD).decorate(ITALIC)
                }
            list.add(
                ChatFormatIT(
                    sender,
                    "***some complicated ||test message|| with [links](https://chromagaming.figytuna.com) and other __greatness__ by NorbiPeti***",
                    whiteBoldItalic.apply("some complicated "),
                    whiteBoldItalic.apply("test message").decorate(OBFUSCATED)
                        .hoverEvent(hoverEvent(SHOW_TEXT, Component.text("test message"))),
                    whiteBoldItalic.apply(" with "),
                    whiteBoldItalic.apply("links").clickEvent(clickEvent(OPEN_URL, "https://chromagaming.figytuna.com"))
                        .decorate(UNDERLINED).hoverEvent(hoverEvent(SHOW_TEXT, Component.text("Click to open").color(NamedTextColor.BLUE))),
                    whiteBoldItalic.apply(" and other "),
                    whiteBoldItalic.apply("greatness").decorate(UNDERLINED),
                    whiteBoldItalic.apply(" by "),
                    whiteBoldItalic.apply("§bNorbiPeti§r").color(NamedTextColor.AQUA)
                )
            ) //§b: flair color
            list.add(
                ChatFormatIT(
                    sender, "hey @console", Component.text("hey ").color(WHITE),
                    Component.text("@console").color(NamedTextColor.AQUA)
                )
            )*/

            return list
        }

        fun getClickableLink(text: String, url: String): String {
            return "<u><hover:show_text:\"<blue>Click to open</blue>\"><click:open_url:\"$url\">$text</click></hover></u>"
        }
    }
}
