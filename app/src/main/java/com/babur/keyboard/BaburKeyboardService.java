package com.babur.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import java.util.*;

public class BaburKeyboardService extends InputMethodService {
    private LinearLayout root, suggestionRow, keyArea, toolRow;
    private int themeIndex = 0;
    private String lang = "ps", panel = "letters";
    private boolean symbols = false, shifted = false;
    private final String[] pashto = "ا آ ب پ ت ټ ث ج چ ح خ څ ځ د ډ ذ ر ړ ږ ز ژ س ښ ش ص ض ط ظ ع غ ف ق ک ګ گ ل م ن ڼ و ه ھ ء ی ې ي ئ ۍ ے".split(" ");
    private final String[] dari = "ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی ي ء".split(" ");
    private final String[] english = "q w e r t y u i o p a s d f g h j k l z x c v b n m".split(" ");
    private final String[] digits = "1 2 3 4 5 6 7 8 9 0 @ # $ % & * - + ( ) / : ; ! ? ' \" , .".split(" ");
    private final String[] harakat = {"َ","ِ","ُ","ً","ٍ","ٌ","ْ","ّ","ٓ","ٰ","ٖ","ٗ","ۡ","ۢ","ۣ","ۥ","ۦ","ۧ","ۨ","ـ"};
    private final String[] arabicWords = {
        "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ","الْحَمْدُ لِلّٰهِ","سُبْحَانَ اللّٰهِ","اللّٰهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللّٰهَ","لَا إِلٰهَ إِلَّا اللّٰهُ","إِنْ شَاءَ اللّٰهُ","مَا شَاءَ اللّٰهُ",
        "صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ","رَضِيَ اللّٰهُ عَنْهُ","رَضِيَ اللّٰهُ عَنْهَا",
        "رَضِيَ اللّٰهُ عَنْهُمَا","رَضِيَ اللّٰهُ عَنْهُمْ","رَحِمَهُ اللّٰهُ","سُبْحَانَهُ وَتَعَالَى",
        "جَزَاكَ اللّٰهُ خَيْرًا","بَارَكَ اللّٰهُ فِيكَ","السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ",
        "إِنَّا لِلّٰهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ"
    };
    private final String[] dictionary = {
        "زه","زما","زموږ","مونږ","موږ","ته","تاسو","ستاسو","هغه","هغوی","دا","دغه","دې","دی","ده","دي",
        "څنګه","ولې","څه","څوک","چې","چېرته","کله","کوم","کومه","کومو","څومره","ولې","هم","خو","او","نه","هو",
        "ښه","ډېر","ډېره","ډېرې","لوی","کوچنی","نوی","زوړ","ښکلی","ښکلې","مننه","مننه کوم","مهرباني","مهرباني وکړئ",
        "سلام","سلامونه","السلام علیکم","وعلیکم السلام","ستړی مه شې","خدای پامان","بخښنه","بښنه غواړم",
        "پښتو","پښتانه","پښتون","پښتنې","افغانستان","افغان","ننګرهار","جلال اباد","کابل","کندهار",
        "کتاب","کتابتون","قلم","کاغذ","ښوونځی","پوهنتون","زده کړه","زده کړې","ښوونکی","زده کوونکی",
        "کور","کورنۍ","مور","پلار","ورور","خور","ملګری","ملګرې","ماشوم","خلک","انسان","سړی","ښځه",
        "اوبه","ډوډۍ","خواړه","چای","شیدې","مڼه","انار","ډاکټر","روغتیا","روغتون","درمل","نرس","نرسنګ",
        "کار","دنده","پیسې","وخت","ورځ","شپه","سهار","ماښام","نن","پرون","سبا","اوس","وروسته","مخکې",
        "غواړم","کوم","کوي","وکړئ","وکړم","وکړه","وکړي","لرم","لري","شته","نشته","کېږي","شو","شوه",
        "لیکل","لوستل","ویل","تلل","راتلل","کول","کتل","اورېدل","پوهېدل","مرسته","اړتیا","پوښتنه","ځواب",
        "الله","الحمد لله","ان شاء الله","ما شاء الله","سبحان الله","الله اکبر","قرآن","اسلام","مسلمان",
        "the","this","that","there","their","then","than","thanks","thank you","hello","help","have","has",
        "good","great","what","when","where","which","who","why","with","you","your","are","and","for",
        "from","friend","please","people","Pashto","Afghanistan","book","keyboard","language","beautiful",
        "I","am","is","it","we","they","my","me","to","of","in","on","not","yes","no"
    };

    // Offline Pashto-English starter dictionary. Each pair works in both search directions.
    private final String[][] bilingualPairs = {
        {"سلام","hello"},
        {"مننه","thank you"},
        {"مهرباني","please"},
        {"بخښنه","sorry"},
        {"هو","yes"},
        {"نه","no"},
        {"ښه","good"},
        {"بد","bad"},
        {"ښکلی","beautiful"},
        {"لوی","big"},
        {"کوچنی","small"},
        {"نوی","new"},
        {"زوړ","old"},
        {"چټک","fast"},
        {"ورو","slow"},
        {"اسانه","easy"},
        {"سخت","difficult"},
        {"سم","correct"},
        {"غلط","wrong"},
        {"ملګری","friend"},
        {"زه","I"},
        {"ته","you"},
        {"هغه","he"},
        {"هغې","she"},
        {"موږ","we"},
        {"هغوی","they"},
        {"زما","my"},
        {"ستا","your"},
        {"زموږ","our"},
        {"دوی","their"},
        {"دا","this"},
        {"هغه","that"},
        {"څوک","who"},
        {"څه","what"},
        {"چېرته","where"},
        {"کله","when"},
        {"ولې","why"},
        {"څنګه","how"},
        {"کوم","which"},
        {"څومره","how much"},
        {"کور","house"},
        {"کورنۍ","family"},
        {"مور","mother"},
        {"پلار","father"},
        {"ورور","brother"},
        {"خور","sister"},
        {"زوی","son"},
        {"لور","daughter"},
        {"ماشوم","child"},
        {"سړی","man"},
        {"ښځه","woman"},
        {"خلک","people"},
        {"نوم","name"},
        {"ملګرتیا","friendship"},
        {"کار","work"},
        {"دنده","job"},
        {"پیسې","money"},
        {"وخت","time"},
        {"ورځ","day"},
        {"شپه","night"},
        {"کتاب","book"},
        {"قلم","pen"},
        {"کاغذ","paper"},
        {"ښوونځی","school"},
        {"پوهنتون","university"},
        {"ښوونکی","teacher"},
        {"زده کوونکی","student"},
        {"زده کړه","education"},
        {"پوښتنه","question"},
        {"ځواب","answer"},
        {"ژبه","language"},
        {"کلمه","word"},
        {"جمله","sentence"},
        {"لیک","letter"},
        {"لوستل","read"},
        {"لیکل","write"},
        {"اورېدل","listen"},
        {"خبرې","talk"},
        {"پوهه","knowledge"},
        {"قاموس","dictionary"},
        {"اوبه","water"},
        {"ډوډۍ","bread"},
        {"خواړه","food"},
        {"شیدې","milk"},
        {"چای","tea"},
        {"مڼه","apple"},
        {"انار","pomegranate"},
        {"مالګه","salt"},
        {"بوره","sugar"},
        {"غوښه","meat"},
        {"وریجې","rice"},
        {"میوه","fruit"},
        {"سبزي","vegetable"},
        {"لوږه","hunger"},
        {"تنده","thirst"},
        {"بدن","body"},
        {"سر","head"},
        {"سترګه","eye"},
        {"غوږ","ear"},
        {"پوزه","nose"},
        {"خوله","mouth"},
        {"غاښ","tooth"},
        {"لاس","hand"},
        {"پښه","foot"},
        {"زړه","heart"},
        {"وینه","blood"},
        {"هډوکی","bone"},
        {"پوستکی","skin"},
        {"معده","stomach"},
        {"سږي","lungs"},
        {"روغتیا","health"},
        {"ناروغي","illness"},
        {"ډاکټر","doctor"},
        {"روغتون","hospital"},
        {"درمل","medicine"},
        {"نرس","nurse"},
        {"درد","pain"},
        {"تبه","fever"},
        {"ټوخی","cough"},
        {"ساه","breath"},
        {"افغانستان","Afghanistan"},
        {"پښتو","Pashto"},
        {"انګلیسي","English"},
        {"دري","Dari"},
        {"کابل","Kabul"},
        {"جلال اباد","Jalalabad"},
        {"ننګرهار","Nangarhar"},
        {"ښار","city"},
        {"کلی","village"},
        {"هېواد","country"},
        {"سړک","road"},
        {"بازار","market"},
        {"دوکان","shop"},
        {"جومات","mosque"},
        {"مسجد","mosque"},
        {"نن","today"},
        {"پرون","yesterday"},
        {"سبا","tomorrow"},
        {"اوس","now"},
        {"سهار","morning"},
        {"ماښام","evening"},
        {"ژر","soon"},
        {"وروسته","later"},
        {"مخکې","before"},
        {"تل","always"},
        {"کله ناکله","sometimes"},
        {"دلته","here"},
        {"هلته","there"},
        {"دننه","inside"},
        {"بهر","outside"},
        {"غواړم","want"},
        {"لرم","have"},
        {"شته","there is"},
        {"نشته","there is not"},
        {"کول","do"},
        {"تلل","go"},
        {"راتلل","come"},
        {"خوړل","eat"},
        {"څښل","drink"},
        {"کتل","see"},
        {"ویل","say"},
        {"مرسته","help"},
        {"پیل","begin"},
        {"پای","end"},
        {"پوهېدل","understand"},
        {"مینه","love"},
        {"خوشحالي","happiness"},
        {"ازادي","freedom"},
        {"امنیت","security"},
        {"سوله","peace"}
    };
    private LinkedHashMap<String,String> bilingualDictionary(){
        LinkedHashMap<String,String> map=new LinkedHashMap<>();
        for(String[] pair:bilingualPairs){map.put(pair[0],pair[1]);map.put(pair[1],pair[0]);}
        return map;
    }

    @Override public View onCreateInputView() {
        themeIndex = getPrefs().getInt("theme", 0);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);
        root.setPadding(4,3,4,4);
        root.setBackgroundColor(bg());

        suggestionRow = new LinearLayout(this);
        suggestionRow.setGravity(Gravity.CENTER_VERTICAL);
        suggestionRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(suggestionRow,new LinearLayout.LayoutParams(-1,dp(48)));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER);
        top.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        addTopButton(top,"پښتو",()->setLang("ps"));
        addTopButton(top,"دری",()->setLang("fa"));
        addTopButton(top,"EN",()->setLang("en"));
        addTopButton(top,"⚙ Settings",()->{panel=panel.equals("settings")?"letters":"settings";refreshKeys();});
        root.addView(top,new LinearLayout.LayoutParams(-1,dp(32)));

        toolRow = new LinearLayout(this);
        toolRow.setGravity(Gravity.CENTER);
        addToolButton(toolRow,"حروف",()->{panel="letters";refreshKeys();});
        addToolButton(toolRow,"حرکات",()->{panel="harakat";refreshKeys();});
        addToolButton(toolRow,"عربي کلمې",()->{panel="phrases";refreshKeys();});
        addToolButton(toolRow,"📋",()->{panel="clipboard";refreshKeys();});
        addToolButton(toolRow,"×",()->{panel=panel.equals("dictionary")?"letters":"dictionary";refreshKeys();});
        root.addView(toolRow,new LinearLayout.LayoutParams(-1,dp(34)));

        keyArea = new LinearLayout(this);
        keyArea.setOrientation(LinearLayout.VERTICAL);
        keyArea.setLayoutDirection((lang.equals("ps") || lang.equals("fa")) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        root.addView(keyArea,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER);
        TextView name = new TextView(this);
        name.setText("𝓑𝓪𝓫𝓾𝓻 𝓟𝓪𝓼𝓱𝓽𝓸 𝓚𝓮𝔂𝓫𝓸𝓪𝓻𝓭 : 𝓑𝔂 𝓐𝔂𝓸𝓫 𝓚𝓱𝓪𝓷 𝓑𝓪𝓫𝓾𝓻");
        name.setTextColor(themeIndex==1?Color.LTGRAY:Color.DKGRAY); name.setTextSize(10); name.setTypeface(Typeface.SERIF,Typeface.ITALIC);
        footer.addView(name); root.addView(footer,new LinearLayout.LayoutParams(-1,dp(22)));
        refreshKeys();
        return root;
    }

    private SharedPreferences getPrefs(){return getSharedPreferences("babur_keyboard",MODE_PRIVATE);}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private int bg(){int[] c={Color.rgb(231,239,235),Color.rgb(24,29,35),Color.rgb(226,237,255),Color.rgb(246,232,250),Color.rgb(255,240,222)};return c[themeIndex%5];}
    private int keyColor(){int[] c={Color.WHITE,Color.rgb(49,58,66),Color.WHITE,Color.WHITE,Color.WHITE};return c[themeIndex%5];}
    private int fg(){return themeIndex==1?Color.WHITE:Color.rgb(27,37,34);}
    private int accent(){int[] c={Color.rgb(12,119,79),Color.rgb(93,220,166),Color.rgb(35,91,172),Color.rgb(139,54,160),Color.rgb(176,91,26)};return c[themeIndex%5];}
    private GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(10));d.setStroke(dp(1),themeIndex==1?Color.rgb(75,86,95):Color.rgb(225,229,227));return d;}
    private Button button(String s,boolean small){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(fg());b.setTextSize(small?14:23);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(1,0,1,0);
        b.setBackground(shape(keyColor()));return b;
    }
    private void addTopButton(LinearLayout row,String s,Runnable action){Button b=button(s,true);b.setOnClickListener(v->action.run());row.addView(b,new LinearLayout.LayoutParams(-2,dp(32)));}
    private void addToolButton(LinearLayout row,String s,Runnable action){Button b=button(s,true);b.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(30),1);lp.setMargins(dp(2),0,dp(2),0);row.addView(b,lp);}
    private void showSettings(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        TextView h=new TextView(this);h.setText("⚙ Settings");h.setTextSize(22);h.setTextColor(fg());content.addView(h);
        TextView label=new TextView(this);label.setText("Themes");label.setTextSize(19);label.setTextColor(fg());content.addView(label);
        String[] names={"Emerald","Dark","Ocean","Purple","Gold"};
        for(int i=0;i<names.length;i++){final int n=i;Button b=button((themeIndex==i?"✓ ":"")+names[i],true);b.setOnClickListener(v->{themeIndex=n;getPrefs().edit().putInt("theme",n).apply();refreshKeys();});content.addView(b,new LinearLayout.LayoutParams(-1,dp(44)));}
        Button clip=button("Clipboard",true);clip.setOnClickListener(v->{panel="clipboard";refreshKeys();});content.addView(clip);
        TextView credit=new TextView(this);credit.setText("About\\nDeveloper: Ayoub Khan Babur\\natalkh477@gmail.com");credit.setTextSize(16);credit.setTextColor(fg());credit.setGravity(Gravity.CENTER);content.addView(credit);
        Button back=button("بېرته کیبورډ ته",false);back.setOnClickListener(v->{panel="letters";refreshKeys();});content.addView(back);
        scroll.addView(content);keyArea.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
    }
    private void showClipboard(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        Button back=button("← بېرته",true);back.setOnClickListener(v->{panel="letters";refreshKeys();});content.addView(back);
        Button capture=button("د موبایل Clipboard متن ساتل",true);
        capture.setOnClickListener(v->{
            try{
                android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                if(cm!=null&&cm.hasPrimaryClip()&&cm.getPrimaryClip()!=null){
                    CharSequence cs=cm.getPrimaryClip().getItemAt(0).getText();
                    if(cs!=null&&cs.length()>0){String value=cs.toString();if(value.length()>10000)value=value.substring(0,10000);
                        org.json.JSONArray arr=clips();boolean exists=false;
                        for(int i=0;i<arr.length();i++)if(value.equals(arr.optJSONObject(i).optString("text")))exists=true;
                        if(!exists){org.json.JSONObject item=new org.json.JSONObject();item.put("text",value);item.put("pin",false);arr.put(item);saveClips(arr);}
                        refreshKeys();return;
                    }
                }
                Toast.makeText(this,"Clipboard کې متن نشته",Toast.LENGTH_SHORT).show();
            }catch(Exception e){Toast.makeText(this,"متن ونه ساتل شو",Toast.LENGTH_SHORT).show();}
        });content.addView(capture);
        org.json.JSONArray arr=clips();
        for(int i=arr.length()-1;i>=0;i--){
            final int index=i;org.json.JSONObject item=arr.optJSONObject(i);if(item==null)continue;
            String value=item.optString("text");boolean pinned=item.optBoolean("pin");
            LinearLayout row=new LinearLayout(this);
            Button paste=button(value,true);paste.setSingleLine(true);paste.setOnClickListener(v->{panel="letters";commit(value);refreshKeys();});
            row.addView(paste,new LinearLayout.LayoutParams(0,dp(48),1));
            Button pin=button(pinned?"★":"☆",true);pin.setOnClickListener(v->{try{item.put("pin",!pinned);saveClips(arr);refreshKeys();}catch(Exception ignored){}});row.addView(pin);
            Button del=button("×",true);del.setOnClickListener(v->{arr.remove(index);saveClips(arr);refreshKeys();});row.addView(del);
            content.addView(row);
        }
        scroll.addView(content);keyArea.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
    }
    private org.json.JSONArray clips(){try{return new org.json.JSONArray(getPrefs().getString("clips","[]"));}catch(Exception e){return new org.json.JSONArray();}}
    private void saveClips(org.json.JSONArray arr){getPrefs().edit().putString("clips",arr.toString()).apply();}
private void nextTheme(){themeIndex=(themeIndex+1)%5;getPrefs().edit().putInt("theme",themeIndex).apply();refreshKeys();}
    private void setLang(String l){lang=l;symbols=false;panel="letters";refreshKeys();}
    private void addKeyRow(String[] values,int start,int end,int height){
        LinearLayout row=new LinearLayout(this);
        boolean rightToLeft=(lang.equals("ps")||lang.equals("fa"))&&!symbols;

        // Keep the physical container LTR and reverse child insertion for RTL languages.
        // This guarantees the first Pashto/Dari character appears at the RIGHT edge
        // even on Android devices that do not correctly mirror LinearLayout children.
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for(int n=0;n<end-start;n++){
            int i=rightToLeft ? end-1-n : start+n;
            final String ch=values[i];
            Button b=button(ch,false);
            b.setTextSize(ch.length()>2?16:23);
            if(rightToLeft){
                b.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
                b.setTextDirection(View.TEXT_DIRECTION_RTL);
            } else {
                b.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                b.setTextDirection(View.TEXT_DIRECTION_LTR);
            }
            b.setGravity(Gravity.CENTER);
            b.setOnClickListener(v->{commit(ch);});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(height),1);
            lp.setMargins(dp(1),dp(2),dp(1),dp(2));
            row.addView(b,lp);
        }
        keyArea.addView(row,new LinearLayout.LayoutParams(-1,dp(height+4)));
    }
    private void refreshKeys(){
        if(root==null||keyArea==null)return;
        root.setBackgroundColor(bg());keyArea.removeAllViews();suggestionRow.removeAllViews();
        showSuggestions();
        if(panel.equals("settings")){showSettings();return;}
        if(panel.equals("clipboard")){showClipboard();return;}
        if(panel.equals("harakat")){addScrollableSection(harakat,42);return;}
        if(panel.equals("phrases")){addScrollableSection(arabicWords,52);return;}
        if(panel.equals("dictionary")){showBilingualDictionary();return;}
        keyArea.setLayoutDirection((lang.equals("ps") || lang.equals("fa")) && !symbols ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        String[] chars=symbols?digits:lang.equals("ps")?pashto:lang.equals("fa")?dari:english;
        int per=lang.equals("en")?10:10;
        for(int i=0;i<chars.length;i+=per)addKeyRow(chars,i,Math.min(i+per,chars.length),43);
        LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);
        addBottomButton(bottom,symbols?"ABC":"?123",()->{symbols=!symbols;refreshKeys();},1);
        addBottomButton(bottom,shifted?"⬆":"⇧",()->{shifted=!shifted;refreshKeys();},1);
        addBottomButton(bottom,"🌐",()->{lang=lang.equals("ps")?"fa":lang.equals("fa")?"en":"ps";symbols=false;refreshKeys();},1);
        addBottomButton(bottom,"،",()->commit("،"),1);
        addBottomButton(bottom,"space",()->commit(" "),3);
        addBottomButton(bottom,"⌫",this::deleteOne,1);
        addBottomButton(bottom,enterLabel(),this::enter,1);
        keyArea.addView(bottom,new LinearLayout.LayoutParams(-1,dp(44)));
        if(shifted&&lang.equals("en")&&!symbols){ /* visual state; English capitals are applied in key rendering below */ }
    }

    // Displays the offline Pashto-English dictionary as selectable word pairs.
    private void showBilingualDictionary(){
        TextView heading=new TextView(this);
        heading.setText("پښتو  ⇄  English   |   آفلاین قاموس");
        heading.setTextColor(accent());heading.setTextSize(14);heading.setGravity(Gravity.CENTER);
        keyArea.addView(heading,new LinearLayout.LayoutParams(-1,dp(32)));
        ScrollView scroll=new ScrollView(this);
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        String filter=currentWord().trim().toLowerCase(Locale.ROOT);
        LinkedHashMap<String,String> entries=bilingualDictionary();
        int shown=0;
        for(Map.Entry<String,String> entry:entries.entrySet()){
            String ps=entry.getKey(),en=entry.getValue();
            if(!filter.isEmpty()&&!ps.toLowerCase(Locale.ROOT).contains(filter)&&!en.toLowerCase(Locale.ROOT).contains(filter))continue;
            LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
            Button left=button(ps,true);left.setTextSize(14);
            Button right=button(en,true);right.setTextSize(14);
            left.setOnClickListener(v->commit(ps));
            right.setOnClickListener(v->commit(en));
            LinearLayout.LayoutParams lp1=new LinearLayout.LayoutParams(0,dp(38),1);
            LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(0,dp(38),1);
            lp1.setMargins(dp(2),dp(2),dp(2),dp(2));lp2.setMargins(dp(2),dp(2),dp(2),dp(2));
            line.addView(left,lp1);line.addView(right,lp2);
            list.addView(line,new LinearLayout.LayoutParams(-1,dp(42)));
            if(++shown>=250)break;
        }
        if(shown==0){
            TextView empty=new TextView(this);empty.setText("کلمه پیدا نه شوه. د پښتو یا انګلیسي کلمه ولیکئ.");
            empty.setTextColor(fg());empty.setGravity(Gravity.CENTER);list.addView(empty);
        }
        scroll.addView(list);
        keyArea.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    }

    private String enterLabel(){int a=getCurrentInputEditorInfo()==null?EditorInfo.IME_ACTION_NONE:getCurrentInputEditorInfo().imeOptions&EditorInfo.IME_MASK_ACTION;return a==EditorInfo.IME_ACTION_SEARCH?"⌕":a==EditorInfo.IME_ACTION_SEND?"➤":a==EditorInfo.IME_ACTION_GO?"Go":"↵";}
    private void addBottomButton(LinearLayout row,String text,Runnable action,int weight){
        Button b=button(text,true);b.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),weight);lp.setMargins(dp(1),dp(1),dp(1),dp(1));row.addView(b,lp);
    }
    private void addScrollableSection(String[] values,int height){
        HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        for(String value:values){Button b=button(value,true);b.setTextSize(value.length()>8?13:17);b.setOnClickListener(v->commit(value));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(height));lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(b,lp);}
        scroll.addView(row);keyArea.addView(scroll,new LinearLayout.LayoutParams(-1,dp(height+8)));
    }
    private void commit(String text){InputConnection ic=getCurrentInputConnection();if(ic!=null){String out=(lang.equals("en")&&shifted&&!symbols)?text.toUpperCase(Locale.ROOT):text;ic.commitText(out,1);if(shifted&&lang.equals("en"))shifted=false;showSuggestions();}}
    private void deleteOne(){
        InputConnection ic=getCurrentInputConnection();if(ic==null)return;
        CharSequence before=ic.getTextBeforeCursor(2,0);
        if(before!=null&&before.length()>=2&&Character.isLowSurrogate(before.charAt(before.length()-1))&&Character.isHighSurrogate(before.charAt(before.length()-2)))ic.deleteSurroundingText(2,0);
        else ic.deleteSurroundingText(1,0);
        showSuggestions();
    }
    private void enter(){InputConnection ic=getCurrentInputConnection();if(ic==null)return;EditorInfo info=getCurrentInputEditorInfo();int action=info==null?EditorInfo.IME_ACTION_NONE:info.imeOptions&EditorInfo.IME_MASK_ACTION;
        if(action==EditorInfo.IME_ACTION_GO||action==EditorInfo.IME_ACTION_SEARCH||action==EditorInfo.IME_ACTION_SEND||action==EditorInfo.IME_ACTION_NEXT)ic.performEditorAction(action);else ic.commitText("\n",1);}
    private String currentWord(){InputConnection ic=getCurrentInputConnection();if(ic==null)return "";CharSequence before=ic.getTextBeforeCursor(80,0);if(before==null)return "";String s=before.toString();int start=s.length();while(start>0&&!Character.isWhitespace(s.charAt(start-1))&&!",.!?،؛:".contains(String.valueOf(s.charAt(start-1))))start--;return s.substring(start);}
    private void showSuggestions(){
        if(suggestionRow==null)return;suggestionRow.removeAllViews();String prefix=currentWord();
        LinkedHashSet<String> matches=new LinkedHashSet<>();String p=prefix.toLowerCase(Locale.ROOT);
        if(!p.isEmpty()){for(String word:allWords()){if(!matchesLanguage(word))continue;if(word.toLowerCase(Locale.ROOT).startsWith(p)&&!word.equalsIgnoreCase(prefix))matches.add(word);if(matches.size()==3)break;}}
        if(p.isEmpty()){String[] defaults=lang.equals("ps")?new String[]{"سلام","مننه","څنګه"}:lang.equals("fa")?new String[]{"سلام","تشکر","خوب"}:new String[]{"hello","thanks","please"};Collections.addAll(matches,defaults);}
        if(matches.isEmpty()){TextView hint=new TextView(this);hint.setText("وړاندې شوې کلمې");hint.setTextColor(fg());hint.setTextSize(10);hint.setGravity(Gravity.CENTER);suggestionRow.addView(hint,new LinearLayout.LayoutParams(0,-1,1));}
        else for(String word:matches){Button b=button(word,true);b.setTextSize(21);b.setSingleLine(true);b.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null){int n=currentWord().length();if(n>0)ic.deleteSurroundingText(n,0);ic.commitText(word+" ",1);}showSuggestions();});suggestionRow.addView(b,new LinearLayout.LayoutParams(0,dp(32),1));}
        Button save=button("＋",true);save.setOnClickListener(v->{String w=currentWord();if(!w.isEmpty()){Set<String> set=new HashSet<>(getPrefs().getStringSet("personal_words",new HashSet<>()));set.add(w);getPrefs().edit().putStringSet("personal_words",set).apply();Toast.makeText(this,"شخصي قاموس ته اضافه شو",Toast.LENGTH_SHORT).show();}});
    }
    private boolean matchesLanguage(String word){
        boolean latin=word.matches(".*[A-Za-z].*");
        if(lang.equals("en"))return latin;
        if(latin)return false;
        if(lang.equals("fa"))return Arrays.asList(dariSuggestions).contains(word);
        return !Arrays.asList(dariSuggestions).contains(word);
    }
    private final String[] dariSuggestions={"سلام","تشکر","ممنون","خوب","بله","نه","کتاب","خانه","دوست","آب","صبح","شب","امروز","فردا","دیروز","کار","درس","مدرسه","دانشگاه","پزشک","بیمار","صحت","شما","من","ما","این","آن","چه","چرا","چگونه","کجا","وقت","روز","زبان","افغانستان","کابل","جلال آباد","خدا","الله","ان شاء الله","الحمد لله"};
    private List<String> allWords(){LinkedHashSet<String> all=new LinkedHashSet<>(Arrays.asList(dictionary));LinkedHashMap<String,String> bilingual=bilingualDictionary();all.addAll(bilingual.keySet());all.addAll(bilingual.values());all.addAll(Arrays.asList(dariSuggestions));all.addAll(getPrefs().getStringSet("personal_words",new HashSet<>()));return new ArrayList<>(all);}
    @Override public void onUpdateSelection(int oldSelStart,int oldSelEnd,int newSelStart,int newSelEnd,int candidatesStart,int candidatesEnd){super.onUpdateSelection(oldSelStart,oldSelEnd,newSelStart,newSelEnd,candidatesStart,candidatesEnd);showSuggestions();}
    @Override public void onStartInput(EditorInfo attribute,boolean restarting){super.onStartInput(attribute,restarting);shifted=false;symbols=false;panel="letters";}
}
