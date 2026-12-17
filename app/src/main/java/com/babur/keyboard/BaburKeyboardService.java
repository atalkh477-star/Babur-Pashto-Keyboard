package com.babur.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.SharedPreferences;
import java.util.*;

public class BaburKeyboardService extends InputMethodService {
    private LinearLayout root, suggestions, keyArea;
    private int themeIndex = 0;
    private String lang = "ps";
    // User alphabet, in requested order. ة appears once only.
    private final String[] pashto = "ا آ ب پ ت ټ ث ج چ ح خ څ ځ د ډ ذ ر ړ ز ژ ږ س ښ ش ص ض ط ظ ع غ ف ق ک ګ گ ل م ن و ه ة ی ې ي ئ ۍ ے ء".split(" ");
    private final String[] dari = "ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی ي ء".split(" ");
    private final String[] english = "q w e r t y u i o p a s d f g h j k l z x c v b n m".split(" ");
    private final String[] harakat = {"َ","ِ","ُ","ً","ٍ","ٌ","ْ","ّ","ٓ","ٰ","ٖ","ٗ","ۡ","ۢ","ۣ","ۥ","ۦ","ۧ","ۨ"};
    private final String[] arabicWords = {
        "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ","الْحَمْدُ لِلّٰهِ","سُبْحَانَ اللّٰهِ","اللّٰهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللّٰهَ","لَا إِلٰهَ إِلَّا اللّٰهُ","إِنْ شَاءَ اللّٰهُ","مَا شَاءَ اللّٰهُ",
        "صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ","رَضِيَ اللّٰهُ عَنْهُ","رَضِيَ اللّٰهُ عَنْهَا","جَزَاكَ اللّٰهُ خَيْرًا"
    };
    private final String[] dictionary = {
        "سلام","سلامونه","السلام علیکم","وعلیکم السلام","مننه","مننه کوم","مهرباني","مهرباني وکړئ",
        "پښتو","پښتانه","پښتون","کتاب","کتابتون","ښوونځی","زده کړه","زده کړې","افغانستان",
        "زه","زما","زموږ","ته","تاسو","هغه","هغوی","دا","دغه","څنګه","ولې","څه","ښه","ډېر","ډېره",
        "کوم","کومه","نن","سبا","الله","الحمد لله","ان شاء الله","بیا","بېرته","کار","کور","ملګری",
        "ملګرې","غواړم","وکړئ","وکړم","لیکل","لوستل","ورځ","شپه","اوس","وروسته","مخکې","ځکه","خو","او",
        "the","this","that","there","their","thanks","thank you","hello","good","great","what","when",
        "where","which","with","you","your","are","and","for"
    };

    @Override public View onCreateInputView() {
        SharedPreferences p = getSharedPreferences("babur", MODE_PRIVATE);
        themeIndex = p.getInt("theme", 0);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(5,4,5,5);
        root.setBackgroundColor(bg());

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = new TextView(this);
        brand.setText("BABUR  •  PASHTO KEYBOARD");
        brand.setTextColor(accent()); brand.setTypeface(Typeface.SERIF,Typeface.BOLD); brand.setTextSize(12);
        brand.setPadding(7,4,4,4);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        addTopButton(top,"PS",()->{lang="ps";refreshKeys();});
        addTopButton(top,"دری",()->{lang="fa";refreshKeys();});
        addTopButton(top,"EN",()->{lang="en";refreshKeys();});
        addTopButton(top,"🎨",this::nextTheme);
        root.addView(top);

        suggestions = new LinearLayout(this);
        suggestions.setGravity(Gravity.CENTER);
        suggestions.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(suggestions,new LinearLayout.LayoutParams(-1,38));
        keyArea = new LinearLayout(this);
        keyArea.setOrientation(LinearLayout.VERTICAL);
        root.addView(keyArea);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER);
        TextView name = new TextView(this);
        name.setText("𝓐𝔂𝓸𝓾𝓫 𝓚𝓱𝓪𝓷 𝓑𝓪𝓫𝓾𝓻");
        name.setTextColor(accent()); name.setTextSize(14); name.setTypeface(Typeface.SERIF,Typeface.BOLD_ITALIC);
        footer.addView(name); root.addView(footer);
        refreshKeys();
        return root;
    }

    private int bg() {
        int[] c={Color.rgb(231,237,235),Color.rgb(25,29,34),Color.rgb(225,235,255),Color.rgb(245,230,250),Color.rgb(255,239,220)};
        return c[themeIndex%5];
    }
    private int keyColor() {
        int[] c={Color.WHITE,Color.rgb(49,57,64),Color.WHITE,Color.WHITE,Color.WHITE};
        return c[themeIndex%5];
    }
    private int fg(){return themeIndex==1?Color.WHITE:Color.rgb(28,38,35);}
    private int accent(){
        int[] c={Color.rgb(13,119,82),Color.rgb(91,220,165),Color.rgb(36,91,170),Color.rgb(137,54,160),Color.rgb(174,91,28)};
        return c[themeIndex%5];
    }
    private GradientDrawable shape(int color){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(13); return d;
    }
    private Button button(String s,boolean small){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(fg());
        b.setTextSize(small?11:18); b.setMinWidth(0); b.setMinimumWidth(0); b.setPadding(1,0,1,0);
        b.setBackground(shape(keyColor())); return b;
    }
    private void addTopButton(LinearLayout row,String s,Runnable action){
        Button b=button(s,true); b.setOnClickListener(v->action.run());
        row.addView(b,new LinearLayout.LayoutParams(0,35,0.65f));
    }
    private void nextTheme(){
        themeIndex=(themeIndex+1)%5;
        getSharedPreferences("babur",MODE_PRIVATE).edit().putInt("theme",themeIndex).apply();
        refreshKeys();
    }
    private void refreshKeys(){
        if(root==null||keyArea==null)return;
        root.setBackgroundColor(bg()); keyArea.removeAllViews(); suggestions.removeAllViews();
        String[] chars=lang.equals("ps")?pashto:lang.equals("fa")?dari:english;
        TextView label=new TextView(this);
        label.setText("Suggested Words  •  وړاندیز شوې کلمې"); label.setTextColor(accent()); label.setTextSize(10);
        label.setPadding(4,1,4,1); keyArea.addView(label);
        showSuggestions();
        int per=lang.equals("en")?10:9;
        for(int i=0;i<chars.length;i+=per){
            LinearLayout row=new LinearLayout(this);
            int end=Math.min(i+per,chars.length);
            for(int j=i;j<end;j++){
                final String ch=chars[j]; Button b=button(ch,false);
                b.setOnClickListener(v->{commit(ch);showSuggestions();});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,43,1);
                lp.setMargins(2,2,2,2);row.addView(b,lp);
            }
            keyArea.addView(row);
        }
        addScrollableSection("عربي حرکات",harakat,34);
        addScrollableSection("عربي کلمې او اسلامي عبارتونه",arabicWords,38);
        LinearLayout actions=new LinearLayout(this);
        addAction(actions,"؟123",()->commit("؟123"));
        addAction(actions,"🌐",()->{lang=lang.equals("ps")?"fa":lang.equals("fa")?"en":"ps";refreshKeys();});
        addAction(actions,"⌫",this::deleteOne);
        addAction(actions,"space",()->commit(" "));
        addAction(actions,"↵",()->{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText("\n",1);});
        keyArea.addView(actions);
        LinearLayout themeRow=new LinearLayout(this);
        addAction(themeRow,"🎨 Theme",this::nextTheme);keyArea.addView(themeRow);
    }
    private void addScrollableSection(String title,String[] values,int height){
        TextView t=new TextView(this);t.setText(title);t.setTextColor(accent());t.setTextSize(11);t.setPadding(4,2,4,0);keyArea.addView(t);
        HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row=new LinearLayout(this);
        for(String value:values){
            Button b=button(value,true);b.setOnClickListener(v->commit(value));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,height);lp.setMargins(2,2,2,2);row.addView(b,lp);
        }
        scroll.addView(row);keyArea.addView(scroll);
    }
    private void addAction(LinearLayout row,String text,Runnable action){
        Button b=button(text,true);b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,42,text.equals("space")?2:1);
        lp.setMargins(2,2,2,2);row.addView(b,lp);
    }
    private void commit(String text){
        InputConnection ic=getCurrentInputConnection();if(ic!=null){ic.commitText(text,1);showSuggestions();}
    }
    private void deleteOne(){
        InputConnection ic=getCurrentInputConnection();if(ic!=null){ic.deleteSurroundingText(1,0);showSuggestions();}
    }
    private String currentWord(){
        InputConnection ic=getCurrentInputConnection();if(ic==null)return "";
        CharSequence before=ic.getTextBeforeCursor(50,0);if(before==null||before.length()==0)return "";
        String s=before.toString();int start=s.length();
        while(start>0&&!Character.isWhitespace(s.charAt(start-1)))start--;
        return s.substring(start);
    }
    private void showSuggestions(){
        if(suggestions==null)return;
        suggestions.removeAllViews();String prefix=currentWord();
        LinkedHashSet<String> matches=new LinkedHashSet<>();
        if(!prefix.isEmpty()){
            String p=prefix.toLowerCase(Locale.ROOT);
            for(String word:dictionary){
                if(word.toLowerCase(Locale.ROOT).startsWith(p)&&!word.equals(prefix))matches.add(word);
                if(matches.size()>=3)break;
            }
        }
        if(matches.isEmpty()){
            TextView hint=new TextView(this);hint.setText("د کلمو وړاندیزونه");hint.setTextColor(fg());hint.setTextSize(11);hint.setGravity(Gravity.CENTER);
            suggestions.addView(hint,new LinearLayout.LayoutParams(-1,-1));return;
        }
        for(String word:matches){
            Button b=button(word,true);
            b.setOnClickListener(v->{
                InputConnection ic=getCurrentInputConnection();
                if(ic!=null){int n=currentWord().length();if(n>0)ic.deleteSurroundingText(n,0);ic.commitText(word+" ",1);}
                showSuggestions();
            });
            suggestions.addView(b,new LinearLayout.LayoutParams(0,35,1));
        }
    }
}
