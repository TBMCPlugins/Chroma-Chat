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
import net.kyori.adventure.text.TextComponent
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
        val expectedcomp = expectedComponent
        val expectedComponents = listOf(expectedcomp.children(emptyList<TextComponent>())) + expectedcomp.children()
        expectedtp.append(filterMapComponents(expectedComponents))
        val json = JSONComponentSerializer.json()
        Assert.assertEquals(json.serialize(expectedtp.build()), json.serialize(tp.build()))
    }

    private fun filterMapComponents(components: List<Component>): List<TextComponent> {
        return components.filterIsInstance<TextComponent>().filter { it.content().isNotEmpty() }
            .map { if (it.color() == null) it.color(WHITE) else it }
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
            list.add(ChatFormatIT(sender, "https://google.hu/", getClickableLink("https://google.hu/")))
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
                    getClickableLink("https://norbipeti.github.io/")
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "*https://norbipeti.github.io/ heh*",
                    "<i>" + getClickableLink("https://norbipeti.github.io/") + "</i><i> heh</i>"
                )
            )
            list.add(ChatFormatIT(sender, "*test _test_ test*", "<i>test test test</i>"))
            list.add(ChatFormatIT(sender, "*test __test__ test*", "<i>test </i><i><u>test</u></i><i> test</i>"))
            list.add(ChatFormatIT(sender, "**test __test__ test**", "<b>test </b><b><u>test</u></b><b> test</b>"))
            list.add(ChatFormatIT(sender, "**test _test_ test**", "<b>test </b><i><b>test</b></i><b> test</b>"))
            list.add(
                ChatFormatIT(
                    sender,
                    "https://norbipeti.github.io/test?test&test#test",
                    getClickableLink("https://norbipeti.github.io/test?test&test#test")
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "[hmm](https://norbipeti.github.io/test)",
                    getClickableLink("hmm", "https://norbipeti.github.io/test")
                )
            )
            list.add(
                ChatFormatIT(
                    sender,
                    "A rainbow text for testing. O",
                    "<red>A</red> <gold>rainbow</gold> <yellow>text</yellow> <green>for</green> <blue>testing.</blue> <dark_purple>O</dark_purple>"
                ).setRainbowMode()
            )
            list.add(ChatFormatIT(sender, "***test*** test", "<i><b>test</b></i> test"))
            list.add(ChatFormatIT(sender, ">test message\nheh", "<green>>test message\nheh</green>"))
            list.add(
                ChatFormatIT(
                    sender,
                    ">A rainbow greentext for testing.",
                    "<green>>A rainbow greentext for testing.</green>"
                ).setRainbowMode()
            )
            list.add(ChatFormatIT(sender, "[here's a link]()", "[here's a link]()"))
            list.add(ChatFormatIT(sender, "[](fakelink)", "[](fakelink)"))
            list.add(ChatFormatIT(sender, "||this is a spoiler||", spoiler("this is a spoiler")))
            val whiteBoldItalic = { text: String -> "<b><i>$text</i></b>" }
            list.add(
                ChatFormatIT(
                    sender,
                    "***some complicated ||test message|| with [links](https://chromagaming.figytuna.com) and other __greatness__ by NorbiPeti***",
                    whiteBoldItalic("some complicated ")
                        + whiteBoldItalic(spoiler("test message"))
                        + whiteBoldItalic(" with ")
                        + whiteBoldItalic(getClickableLink("links", "https://chromagaming.figytuna.com"))
                        + whiteBoldItalic(" and other ")
                        + whiteBoldItalic("<u>greatness</u>")
                        + whiteBoldItalic(" by ")
                        + whiteBoldItalic("<aqua>NorbiPeti</aqua>")
                )
            )
            list.add(ChatFormatIT(sender, "hey @console", "hey <aqua>@console</aqua>"))
            list.add(ChatFormatIT(sender, "hey NorbiNick", "hey <aqua>~NorbiNick</aqua>"))

            return list
        }

        fun getClickableLink(text: String, url: String = text): String {
            return "<u><hover:show_text:\"<blue>Click to open</blue>\"><click:open_url:\"$url\">$text</click></hover></u>"
        }

        fun spoiler(text: String) = "<hover:show_text:\"$text\"><obf>$text</obf></hover>"
    }
}
