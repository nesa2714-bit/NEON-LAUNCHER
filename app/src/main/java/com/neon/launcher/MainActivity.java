package com.neon.launcher;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, top, grid, dock;
    boolean drawer = false, dark = true;
    float downY;
    String bgColor() { return dark ? "#090D1B" : "#EAF0FF"; }
    int fg() { return Color.parseColor(dark ? "#F4F7FF" : "#111A35"); }
    int muted() { return Color.parseColor(dark ? "#9AA8C7" : "#596783"); }
    android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("neon", MODE_PRIVATE);
        dark = prefs.getBoolean("dark", true);
        buildHome();
    }
    GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(28);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }
    TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER);
        return t;
    }
    void base(String title) {
        root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(22, 26, 22, 18);
        root.setBackgroundColor(Color.parseColor(bgColor()));
        setContentView(root);
        TextView head = text(title, 22, fg()); head.setGravity(Gravity.CENTER_VERTICAL);
        head.setTypeface(null, 1); root.addView(head, new LinearLayout.LayoutParams(-1, 58));
    }
    void buildHome() {
        drawer = false; base("NEON  /  " + (Build.VERSION.SDK_INT >= 31 ? "FUTURE HOME" : "HOME"));
        TextView date = text("◉  YOUR SPACE  •  " + new java.text.SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(new Date()), 12, muted());
        root.addView(date, new LinearLayout.LayoutParams(-1, 42));
        TextView clock = text(new java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()), 54, fg());
        clock.setTypeface(null, 1); root.addView(clock, new LinearLayout.LayoutParams(-1, 105));
        TextView search = text("⌕   Search apps", 16, muted());
        search.setBackground(shape(Color.parseColor(dark ? "#17213B" : "#FFFFFF"), Color.parseColor("#536DFF")));
        root.addView(search, new LinearLayout.LayoutParams(-1, 54));
        TextView hint = text("SWIPE UP TO OPEN APP DRAWER", 11, muted());
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, 60); hp.topMargin = 18; root.addView(hint, hp);
        LinearLayout.LayoutParams spacer = new LinearLayout.LayoutParams(-1, 0, 1); root.addView(new View(this), spacer);
        LinearLayout actions = new LinearLayout(this); actions.setGravity(Gravity.CENTER); actions.setOrientation(LinearLayout.HORIZONTAL);
        addAction(actions, "APPS", this::buildDrawer);
        addAction(actions, "WALLPAPER", this::pickWallpaper);
        addAction(actions, dark ? "LIGHT" : "DARK", () -> { dark=!dark; prefs.edit().putBoolean("dark",dark).apply(); buildHome(); });
        root.addView(actions, new LinearLayout.LayoutParams(-1, 70));
        root.setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN){downY=e.getY(); return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                float delta=e.getY()-downY;
                if(delta < -70) buildDrawer();
                else if(Math.abs(delta)<12 && e.getEventTime()-e.getDownTime()>350) buildDrawer();
                return true;
            } return true;
        });
    }
    void addAction(LinearLayout row, String label, Runnable run) {
        TextView b=text(label,11,fg()); b.setTypeface(null,1);
        b.setBackground(shape(Color.parseColor(dark ? "#1A2544" : "#FFFFFF"), Color.parseColor("#536DFF")));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,58,1); p.setMargins(5,0,5,0);
        row.addView(b,p); b.setOnClickListener(v->run.run());
    }
    void buildDrawer() {
        drawer=true; base("APP MATRIX");
        EditText search=new EditText(this); search.setSingleLine(true); search.setHint("Search installed apps");
        search.setTextColor(fg()); search.setHintTextColor(muted());
        search.setBackground(shape(Color.parseColor(dark ? "#17213B" : "#FFFFFF"),0));
        root.addView(search,new LinearLayout.LayoutParams(-1,52));
        ScrollView scroll=new ScrollView(this); LinearLayout list=new LinearLayout(this); list.setOrientation(1); scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        ArrayList<ResolveInfo> apps=getApps();
        Runnable refresh=()->{
            list.removeAllViews();
            String q=search.getText().toString().toLowerCase(Locale.ROOT);
            LinearLayout row=null; int count=0;
            for(ResolveInfo ri:apps){
                String name=ri.loadLabel(getPackageManager()).toString();
                String pkg=ri.activityInfo.packageName;
                if(prefs.getBoolean("hide_"+pkg,false) || !name.toLowerCase(Locale.ROOT).contains(q)) continue;
                if(count%4==0){ row=new LinearLayout(this); row.setGravity(Gravity.TOP); list.addView(row); }
                LinearLayout cell=new LinearLayout(this); cell.setOrientation(1); cell.setGravity(Gravity.CENTER);
                ImageView icon=new ImageView(this);
                try { icon.setImageDrawable(ri.loadIcon(getPackageManager())); } catch(Exception ignored){}
                cell.addView(icon,new LinearLayout.LayoutParams(54,54));
                TextView label=text(name,10,fg()); label.setMaxLines(2);
                cell.addView(label,new LinearLayout.LayoutParams(-1,38));
                row.addView(cell,new LinearLayout.LayoutParams(0,108,1));
                cell.setOnClickListener(v->{ Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER); i.setClassName(pkg,ri.activityInfo.name); try{startActivity(i);}catch(Exception ignored){} });
                cell.setOnLongClickListener(v->{ new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Hide app","Cancel"},(d,w)->{if(w==0){prefs.edit().putBoolean("hide_"+pkg,true).apply(); buildDrawer();}}).show(); return true;});
                count++;
            }
            if(count==0) list.addView(text("No visible apps",14,muted()));
        };
        refresh.run(); search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        LinearLayout bottom=new LinearLayout(this); bottom.setGravity(Gravity.CENTER);
        addAction(bottom,"HOME",this::buildHome);
        addAction(bottom,"HIDDEN APPS",this::showHidden);
        root.addView(bottom,new LinearLayout.LayoutParams(-1,64));
    }
    ArrayList<ResolveInfo> getApps(){
        Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER);
        return new ArrayList<>(getPackageManager().queryIntentActivities(i,0));
    }
    void showHidden(){
        ArrayList<ResolveInfo> hidden=new ArrayList<>();
        for(ResolveInfo r:getApps()) if(prefs.getBoolean("hide_"+r.activityInfo.packageName,false)) hidden.add(r);
        String[] names=new String[hidden.size()];
        for(int x=0;x<hidden.size();x++) names[x]=hidden.get(x).loadLabel(getPackageManager()).toString();
        if(names.length==0){new AlertDialog.Builder(this).setMessage("No hidden apps").setPositiveButton("OK",null).show();return;}
        new AlertDialog.Builder(this).setTitle("Unhide an app").setItems(names,(d,w)->{
            prefs.edit().putBoolean("hide_"+hidden.get(w).activityInfo.packageName,false).apply(); buildDrawer();
        }).setNegativeButton("Close",null).show();
    }
    void pickWallpaper(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,42);
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==42 && res==RESULT_OK && data!=null){
            Uri uri=data.getData();
            try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
            prefs.edit().putString("wallpaper",uri.toString()).apply();
            try{
                Bitmap bm=android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(),uri);
                getWindow().getDecorView().setBackground(new BitmapDrawable(getResources(),bm));
            }catch(Exception ignored){}
            buildHome();
        }
    }
    @Override public void onBackPressed(){ if(drawer) buildHome(); else super.onBackPressed(); }
}
