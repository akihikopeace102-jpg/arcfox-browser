# GeckoView / Mozilla components ship consumer rules, but keep app classes stable.
-keep class com.arcfox.browser.** { *; }

# Keep GeckoView JNI-facing classes if R8 gets aggressive.
-keep class org.mozilla.geckoview.** { *; }
-keep class org.mozilla.gecko.** { *; }
