package com.silah.app

/** نبرة الشخصية: مرحة، لغة ألعاب/Gen Z. عدّل الجمل براحتك. */
object Messages {
    fun pre(name: String) = listOf(
        "⏳ أذان $name بعد ١٠ دقايق. اعمل Save للعبة يا بطل",
        "🎮 فاضل ١٠ دقايق على $name. خلّص الراوند اللي ماسكه",
        "⚠️ تحذير: $name جاية في الـ Loading. جهّز نفسك"
    ).random()

    fun at(name: String) = listOf(
        "🔔 $name وصلت. الـ Boss Fight بتاعك مستني",
        "🕌 دخل وقت $name. اعمل Pause وتعالى",
        "✨ مهمة جديدة: صلاة $name. الجايزة Streak"
    ).random()

    fun late(name: String) = listOf(
        "😭 انت عامل AFK من وقت $name. قوم صلي",
        "🥺 $name لسه مستنياك. الـ Streak في خطر",
        "💀 الـ Combo هيتكسر لو ما صليتش $name"
    ).random()
}