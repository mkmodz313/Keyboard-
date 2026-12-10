package com.myra.assistant.keyboard

/**
 * Picture suggestions: the word you type (English, Roman Urdu/Hindi, Urdu script, Hindi script)
 * is matched to related emoji pictures that show next to the word suggestions.
 */
object KbEmojiSuggest {

    private val TABLE = """
love,luv,lover,pyaar,pyar,mohabbat,ishq,محبت,پیار,عشق,प्यार,प्रेम,मोहब्बत=❤️ 😍 🥰 💕 😘 💖 💞
heart,dil,دل,दिल=❤️ 💜 💙 💚 💛 🧡 🖤
kiss,bosa,بوسہ,चुम्मा=😘 💋 😚 😗
hug,gale,گلے=🤗 🫂 💞
miss,yaad,یاد,याद=🥺 😢 💔 😔
happy,khush,khushi,خوش,خوشی,खुश,खुशी=😊 😄 😁 🥳 ☺️
sad,udaas,اداس,उदास,dukh,غم,gham=😢 😭 😞 💔 🥺
cry,crying,ro,rona,رونا,रोना=😭 😢 🥺 😿
laugh,lol,haha,hasna,hansi,ہنسی,ہنسنا,हँसी,हंसी=😂 🤣 😆 😄
funny,mazaq,مذاق,मज़ाक=😂 🤣 😜 🤪
angry,gussa,غصہ,गुस्सा,naraz,ناراض=😡 😠 🤬 😤
cool,awesome,great,zabardast,زبردست,शानदार=😎 🔥 👌 💯 😍
good,acha,accha,achha,اچھا,अच्छा=👍 😊 👌 ✅
nice,wah,wow,واہ,वाह=👏 😍 🤩 👌 🔥
bad,bura,برا,बुरा=👎 😞 😒
ok,okay,theek,thik,ٹھیک,ठीक=👌 👍 ✅
yes,haan,han,ji,ہاں,جی,हाँ,हां,जी=✅ 👍 😊
no,nahi,nahin,نہیں,नहीं=❌ 🙅 👎
thanks,thank,thanx,shukriya,shukria,شکریہ,धन्यवाद,शुक्रिया=🙏 😊 🤝 ❤️
please,plz,pls,meherbani,مہربانی=🙏 🥺 😇
sorry,maaf,maafi,معاف,معذرت,माफ़,माफ़ी=🙏 😔 🥺 😞
hello,hi,hey,salam,salaam,salaam,سلام,नमस्ते,सलाम=👋 😊 🤗 🙌
assalamualaikum,assalamoalaikum,السلام=🤝 🙏 ☪️ 🌙
bye,goodbye,khuda,alvida,الوداع,अलविदा=👋 😢 🙏
welcome,khushamdeed,خوش=🤗 🌹 😊
birthday,bday,salgirah,سالگرہ,जन्मदिन=🎂 🎉 🥳 🎁 🎈
congratulations,congrats,mubarak,mubarakbad,مبارک,مبارکباد,मुबारक,बधाई=🎉 🥳 👏 🎊 🌹
eid,عید,ईद=🌙 ☪️ 🕌 🎉 🤲
ramadan,ramzan,رمضان,रमज़ान=🌙 ☪️ 🕌 🤲
allah,اللہ,अल्लाह,god,khuda,خدا=☪️ 🤲 🕌 🙏
dua,دعا,दुआ,pray,prayer,namaz,نماز,नमाज़=🤲 🙏 🕌 ☪️
mashallah,mashaallah,ماشاءاللہ=🌟 ✨ 🤲 😍
inshallah,inshaallah,انشاءاللہ=🤲 🕌 ☪️
alhamdulillah,الحمدللہ=🤲 ☪️ 🌟
quran,qur'an,قرآن=📖 🕌 ☪️
masjid,mosque,مسجد=🕌 ☪️ 🤲
good morning,morning,subah,صبح,सुबह=🌅 ☀️ 🌞 ☕
night,raat,رات,रात,goodnight=🌙 😴 ⭐ 🌃
sleep,sona,سونا,सोना,neend,نیند=😴 💤 🛌 🥱
sun,suraj,سورج,सूरज=☀️ 🌞 🌅
moon,chand,چاند,चाँद,चांद=🌙 🌝 ✨ ⭐
star,sitara,ستارہ,सितारा,stars=⭐ 🌟 ✨ 💫
rain,barish,بارش,बारिश,baarish=🌧️ ☔ 🌦️ 💧
snow,baraf,برف,बर्फ़=❄️ ☃️ 🌨️
cold,thand,سردی,ٹھنڈ,ठंड,sardi=🥶 ❄️ 🧣
hot,garmi,گرمی,गर्मी=🥵 🔥 ☀️
fire,aag,آگ,आग=🔥 🚒 💥
flower,phool,پھول,फूल,flowers=🌸 🌹 🌷 🌺 💐
rose,gulab,گلاب,गुलाब=🌹 🥀 💐
tea,chai,چائے,चाय=☕ 🍵 🫖
coffee,coffe,کافی,कॉफी=☕ 😋
food,khana,کھانا,खाना,eat,khao=🍽️ 😋 🍛 🍕
hungry,bhook,بھوک,भूख=😋 🍔 🍕 🍛
pizza=🍕 😋 🧀
burger=🍔 🍟 😋
biryani,chawal,rice,چاول,चावल=🍛 🍚 😋
chicken,murgh,مرغی,चिकन=🍗 🍖 🐔
cake,کیک,केक=🎂 🍰 🧁
icecream,ice cream,kulfi,آئسکریم=🍦 🍨 🍧
water,pani,پانی,पानी=💧 🚰 🌊
juice,sharbat,جوس=🧃 🍹 🥤
fruit,phal,پھل,फल=🍎 🍌 🍇 🍓
mango,aam,آم,आम=🥭 😋
apple,seb,سیب,सेब=🍎 🍏
banana,kela,کیلا,केला=🍌
home,ghar,گھر,घर,house=🏠 🏡 🛋️
car,gaari,gadi,گاڑی,गाड़ी=🚗 🚙 🏎️
bike,motorcycle,bike,موٹرسائیکل=🏍️ 🚲 🛵
bus=🚌 🚍
train,rail,ٹرین,ट्रेन=🚆 🚂 🚄
plane,flight,jahaz,جہاز,हवाई=✈️ 🛫 🌍
travel,safar,سفر,सफ़र,trip=✈️ 🧳 🌍 🏞️
phone,mobile,call,فون,موبائل,फोन,मोबाइल=📱 📞 ☎️ 🤳
message,msg,sms,text,پیغام,मैसेज=💬 📩 ✉️ 📨
mail,email,ای میل=📧 ✉️ 📬
money,paisa,paise,پیسہ,پیسے,पैसा,पैसे,cash,rupees,rupay=💰 💵 🤑 💸
work,kaam,کام,काम,job,office=💼 👨‍💻 🏢 🛠️
study,padhai,پڑھائی,पढ़ाई,school,college,exam=📚 ✏️ 🎓 📝
book,kitab,کتاب,किताब=📖 📚 📕
music,gaana,gana,song,گانا,गाना,sangeet=🎵 🎶 🎧 🎤
dance,naach,nachna,ناچ,नाच=💃 🕺 🎶
game,gaming,khel,کھیل,खेल,play=🎮 🕹️ 🎲 🎯
cricket,کرکٹ,क्रिकेट=🏏 🏟️ 🏆
football,soccer,فٹبال,फुटबॉल=⚽ 🥅 🏆
win,jeet,جیت,जीत,winner=🏆 🥇 🎉 💪
lose,haar,ہار,हार=😞 😔 💔
strong,taqat,طاقت,ताकत,power,gym=💪 🔥 🏋️
friend,dost,yaar,دوست,یار,दोस्त,यार,friends=🤝 👫 😊 🫶
brother,bhai,بھائی,भाई,bro=👬 🤝 😎
sister,behen,bahan,بہن,बहन,sis=👭 🥰 💕
mother,maa,mummy,mom,ammi,ماں,امی,माँ,मां,मम्मी=👩 ❤️ 🤱 🥰
father,baba,papa,dad,abbu,ابو,پاپا,पापा,अब्बू=👨 ❤️ 🤝
baby,bacha,bachcha,بچہ,बच्चा,kid=👶 🍼 🥰
family,khandan,parivar,خاندان,परिवार=👨‍👩‍👧‍👦 🏠 ❤️
wedding,shaadi,shadi,شادی,शादी,nikah,نکاح=💍 👰 🤵 🎊
king,badshah,بادشاہ,बादशाह,raja=👑 🤴 🦁
queen,rani,ملکہ,रानी,princess=👑 👸 💖
beautiful,pretty,khoobsurat,khubsurat,خوبصورت,खूबसूरत,sundar=😍 ✨ 🌹 🥰
cute,pyara,pyari,پیارا,پیاری,प्यारा,प्यारी=🥰 😍 🐰 🧸
smile,muskurahat,مسکراہٹ,मुस्कान=😊 😁 🙂 ☺️
sweet,meetha,mitha,میٹھا,मीठा=🍬 🍭 🍯 😋
dog,kutta,کتا,कुत्ता=🐶 🐕 🦮
cat,billi,بلی,बिल्ली=🐱 🐈 😺
bird,parinda,چڑیا,پرندہ,चिड़िया=🐦 🕊️ 🦜
horse,ghora,گھوڑا,घोड़ा=🐴 🏇
lion,sher,شیر,शेर=🦁 🐯
bear=🐻 🧸
tiger=🐯 🐅
butterfly,titli,تتلی,तितली=🦋 🌸
rabbit,bunny,khargosh,خرگوش=🐰 🐇
monkey,bandar,بندر,बंदर=🐵 🙈 🙊
fish,machli,مچھلی,मछली=🐟 🐠 🎣
time,waqt,وقت,समय,clock,ghadi=⏰ 🕐 ⌛
late,der,دیر,देर=⏳ 😬 ⏰
fast,jaldi,جلدی,जल्दी,speed=⚡ 🏃 🚀
slow,dheere,dhire,آہستہ,धीरे=🐢 🐌
lucky,naseeb,نصیب,किस्मत,kismat,qismat,قسمت=🍀 🤞 ✨
dream,khwab,خواب,ख़्वाब,sapna=💭 ✨ 😴 🌈
idea,soch,سوچ,सोच,think,socho=💡 🤔 🧠
think,thinking=🤔 💭 🧐
smart,intelligent,hoshiyar,ہوشیار,होशियार=🧠 🤓 😎
shy,sharmana,شرم,शर्म,sharm=😳 🙈 ☺️
scared,dar,ڈر,डर,fear=😱 😨 😰
surprise,hairat,حیرت,हैरानी,shock=😲 😮 🤯 😱
tired,thaka,thak,تھکا,تھکن,थका,थकान=😩 😫 🥱
sick,bimar,bimaar,بیمار,बीमार,fever,bukhar,بخار,बुखार=🤒 🤕 😷 🤧
doctor,daktar,ڈاکٹر,डॉक्टर,hospital=👨‍⚕️ 🏥 💊
medicine,dawai,dawa,دوائی,دوا,दवाई,दवा=💊 💉 🏥
party,function,mehfil,محفل,पार्टी=🎉 🥳 🎊 🍾
gift,tohfa,تحفہ,तोहफ़ा,present=🎁 🎀 💝
shopping,bazaar,بازار,बाज़ार,market,shop=🛍️ 🛒 💳
camera,photo,pic,picture,tasveer,تصویر,फोटो,selfie=📷 🤳 🖼️ 📸
video,vedio,ویڈیو,वीडियो,movie,film=🎬 📹 🎥 🍿
tv,television=📺 🎬
computer,laptop,pc,کمپیوٹر,लैपटॉप=💻 🖥️ ⌨️
internet,wifi,net,انٹرنیٹ=🌐 📶 💻
keyboard,kiboard,کی بورڈ=⌨️ 💻 ✨
india,bharat,بھارت,भारत=🇮🇳
pakistan,paki,پاکستان,पाकिस्तान=🇵🇰 💚
world,duniya,dunya,دنیا,दुनिया=🌍 🌎 🌏
peace,aman,امن,शांति,shanti=☮️ 🕊️ 🙏
help,madad,مدد,मदद=🆘 🙏 🤝
careful,khayal,خیال,ख़्याल=🤝 ⚠️ ❤️
attention,dhyan,توجہ=⚠️ 👀 ❗
look,dekho,dekh,دیکھو,देखो=👀 👁️ 🧐
listen,suno,سنو,सुनो=👂 🎧 🗣️
talk,baat,بات,बात,bolo,بولو=🗣️ 💬 📞
secret,raaz,راز,राज़=🤫 🔒
dont,don't,mat,مت,मत=🚫 🙅 ❌
stop,ruko,رکو,रुको=🛑 ✋ ⛔
go,chalo,چلو,चलो=🚶 🏃 ➡️
come,aao,آؤ,आओ=👋 🤗 ➡️
perfect,mukammal,مکمل,परफेक्ट=💯 👌 ✨ ✅
hundred,100=💯 🔥
one,ek=1️⃣ ☝️
""".trimIndent()

    private val exact = HashMap<String, List<String>>()
    private val keys = ArrayList<String>()

    init {
        for (line in TABLE.lines()) {
            val i = line.indexOf('=')
            if (i <= 0) continue
            val emos = line.substring(i + 1).trim().split(" ").filter { it.isNotEmpty() }
            if (emos.isEmpty()) continue
            for (k in line.substring(0, i).split(",")) {
                val key = k.trim().lowercase()
                if (key.isNotEmpty() && !exact.containsKey(key)) {
                    exact[key] = emos
                    keys.add(key)
                }
            }
        }
    }

    /** Related emoji for the word (exact word, or the start of a longer word like "lov" -> love). */
    fun forWord(word: String): List<String> {
        val w = word.trim().lowercase().trim('\'')
        if (w.isEmpty()) return emptyList()
        exact[w]?.let { return it }
        if (w.length >= 3) {
            for (k in keys) {
                if (k.length > w.length && k.startsWith(w)) return exact[k] ?: emptyList()
            }
        }
        return emptyList()
    }
}
