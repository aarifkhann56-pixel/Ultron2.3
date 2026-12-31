ULTRON2.0 FULL PROJECT STARTER
==============================

इस ZIP में Android Kotlin project का starter source है।

Termux में:
1. ZIP को ~/ULTRON2.0 में extract करें या project folder में files merge करें।
2. Android SDK/Gradle/Java 17 उपलब्ध होना चाहिए।
3. Build:
   gradle assembleDebug --no-daemon

APK:
app/build/outputs/apk/debug/app-debug.apk

Gemini:
- App खोलें।
- अपनी Gemini API key ऐप में दर्ज करके SAVE GEMINI KEY दबाएँ।
- फिर सवाल पूछें।
- API key को साझा न करें। इस starter में key app-private SharedPreferences में है,
  encrypted नहीं है। Production release से पहले Android Keystore encryption जोड़ें।

Modules:
- Gemini network client
- Five model selector (personality labels only; अलग AI models/config अभी नहीं)
- Local key-value Super Brain
- Text-to-Speech
- System Doctor
- Action history
- Task planner (tasks plan करता है, खुद execute नहीं)
- App launcher helper
- Notification listener (permission user को Settings में देना होगा)
- Accessibility event observer (settings में user enable करे; auto-click नहीं)
- Floating ORB (overlay permission user को देना होगा)

महत्वपूर्ण:
यह विस्तारित starter project है, सभी advanced features का पूर्ण production implementation नहीं।
Wake-word always-on detection, speech recognition loop, secure encrypted key vault,
real autonomous execution, full screen understanding, notification reply, RAG/vector DB,
MCP tools, cloud sync और release signing आगे के अलग modules हैं।
Accessibility और notification access संवेदनशील permissions हैं; इन्हें केवल अपनी स्पष्ट अनुमति
से enable करें। ऐप कोई hidden monitoring नहीं करता।
