package com.brightlife.tuitionhisab;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF="tuition_data", KEY="students";
    private static final int CREATE_BACKUP=41, OPEN_BACKUP=42;
    private final ArrayList<JSONObject> students=new ArrayList<>();
    private LinearLayout root, listBox, statsBox;
    private EditText monthInput, searchInput;
    private String month;
    private int blue=Color.rgb(36,99,235), ink=Color.rgb(23,43,77), muted=Color.rgb(98,116,138);

    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(16,42,67)); getWindow().setNavigationBarColor(Color.rgb(16,42,67));
        month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date()); load(); buildUi(); render(); }
    private void load(){ students.clear(); String raw=getPreferences(0).getString(KEY,null);
        try { if(raw!=null){JSONArray a=new JSONArray(raw); for(int i=0;i<a.length();i++)students.add(a.getJSONObject(i));} }
        catch(Exception ignored){students.clear();}
        if(students.isEmpty() && raw==null){String[][] seed={{"স্কুল","3000"},{"মিহুন","4000"},{"পার্থ","5000"},{"নওশীন","2500"},{"নুসরাত","2500"},{"আসিফা","4000"},{"মিম","2500"},{"আরফান ও তার বোন","6000"},{"নিরব","2500"},{"মুত্তাকিন","1500"},{"শিহাব","2500"}};
            for(String[] x:seed){JSONObject o=new JSONObject();try{o.put("id",UUID.randomUUID().toString());o.put("name",x[0]);o.put("fee",Integer.parseInt(x[1]));o.put("payments",new JSONObject());students.add(o);}catch(Exception ignored){}}
            save(); }
    }
    private void save(){JSONArray a=new JSONArray();for(JSONObject o:students)a.put(o);getPreferences(0).edit().putString(KEY,a.toString()).apply();}
    private int num(JSONObject o,String k){return o.optInt(k,0);} private JSONObject payments(JSONObject o){JSONObject p=o.optJSONObject("payments");if(p==null){p=new JSONObject();try{o.put("payments",p);}catch(Exception ignored){}}return p;}
    private int paid(JSONObject o){return payments(o).optInt(month,0);} private String money(int n){return "৳"+String.format(Locale.getDefault(),"%,d",n);}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private Button button(String label){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(13);return b;}
    private void buildUi(){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(16),dp(16),dp(24));root.setBackgroundColor(Color.rgb(243,246,251));scroll.addView(root);setContentView(scroll);
        TextView title=text("📚 টিউশন হিসাব",24,Color.WHITE,true);LinearLayout head=new LinearLayout(this);head.setPadding(dp(16),dp(20),dp(16),dp(20));head.setBackground(bg(Color.rgb(16,42,67),16));head.addView(title);root.addView(head);
        LinearLayout controls=new LinearLayout(this);controls.setOrientation(1);controls.setPadding(0,dp(12),0,dp(8));monthInput=new EditText(this);monthInput.setSingleLine(true);monthInput.setText(month);monthInput.setHint("মাস (YYYY-MM)");controls.addView(text("হিসাবের মাস",13,muted,true));controls.addView(monthInput);
        searchInput=new EditText(this);searchInput.setSingleLine(true);searchInput.setHint("শিক্ষার্থীর নাম খুঁজুন");controls.addView(searchInput);root.addView(controls);
        statsBox=new LinearLayout(this);statsBox.setOrientation(1);statsBox.setPadding(dp(14),dp(12),dp(14),dp(12));statsBox.setBackground(bg(Color.WHITE,14));root.addView(statsBox);
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(1);actions.setPadding(0,dp(10),0,dp(6));Button add=button("＋ নতুন শিক্ষার্থী");add.setOnClickListener(v->studentDialog(null));actions.addView(add);
        Button backup=button("⬇ ব্যাকআপ ডাউনলোড");backup.setOnClickListener(v->createBackup());actions.addView(backup);
        Button restore=button("⬆ ব্যাকআপ ফিরিয়ে আনুন");restore.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,OPEN_BACKUP);});actions.addView(restore);root.addView(actions);
        listBox=new LinearLayout(this);listBox.setOrientation(1);root.addView(listBox);
        monthInput.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){String v=s.toString().trim();if(v.matches("\\d{4}-\\d{2}")){month=v;render();}}public void afterTextChanged(android.text.Editable e){}});
        searchInput.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render();}public void afterTextChanged(android.text.Editable e){}});
    }
    private void render(){if(listBox==null)return;int total=0,got=0;for(JSONObject s:students){total+=num(s,"fee");got+=Math.min(num(s,"fee"),paid(s));}
        statsBox.removeAllViews();statsBox.addView(text("মোট ধার্য: "+money(total),17,ink,true));statsBox.addView(text("আদায়: "+money(got),16,Color.rgb(19,138,91),true));statsBox.addView(text("বকেয়া: "+money(Math.max(0,total-got)),16,Color.rgb(192,57,43),true));statsBox.addView(text("শিক্ষার্থী: "+students.size()+" জন",14,muted,false));
        listBox.removeAllViews();String q=searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);for(JSONObject s:students){String name=s.optString("name");if(!name.toLowerCase(Locale.ROOT).contains(q))continue;int fee=num(s,"fee"),p=paid(s),rem=Math.max(0,fee-p);
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(bg(Color.WHITE,14));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(9);listBox.addView(card,cp);
            card.addView(text(name,18,ink,true));card.addView(text("বেতন: "+money(fee)+"   জমা: "+money(p)+"   বাকি: "+money(rem),14,muted,false));card.addView(text(rem==0?"পরিশোধিত":p>0?"আংশিক জমা":"বকেয়া",13,rem==0?Color.rgb(19,138,91):Color.rgb(192,57,43),true));
            LinearLayout row=new LinearLayout(this);Button pay=button(rem==0?"পরিশোধিত":"টাকা জমা");pay.setEnabled(rem>0);pay.setOnClickListener(v->paymentDialog(s,rem));row.addView(pay,new LinearLayout.LayoutParams(0,-2,1));Button edit=button("এডিট");edit.setOnClickListener(v->studentDialog(s));row.addView(edit,new LinearLayout.LayoutParams(0,-2,1));Button del=button("মুছুন");del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage(name+" মুছে ফেলবেন?").setNegativeButton("না",null).setPositiveButton("হ্যাঁ",(d,w)->{students.remove(s);save();render();}).show());row.addView(del,new LinearLayout.LayoutParams(0,-2,1));card.addView(row);
        }}
    private void studentDialog(JSONObject old){LinearLayout box=new LinearLayout(this);box.setPadding(dp(20),dp(8),dp(20),0);box.setOrientation(1);EditText n=new EditText(this);n.setHint("শিক্ষার্থীর নাম");EditText f=new EditText(this);f.setHint("মাসিক বেতন");f.setInputType(2);if(old!=null){n.setText(old.optString("name"));f.setText(String.valueOf(num(old,"fee")));}box.addView(n);box.addView(f);new AlertDialog.Builder(this).setTitle(old==null?"শিক্ষার্থী যোগ":"তথ্য পরিবর্তন").setView(box).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",(d,w)->{String name=n.getText().toString().trim();if(name.isEmpty()){toast("নাম লিখুন");return;}int fee;try{fee=Integer.parseInt(f.getText().toString());if(fee<0)throw new Exception();}catch(Exception e){toast("সঠিক বেতন লিখুন");return;}try{if(old==null){JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());o.put("payments",new JSONObject());o.put("name",name);o.put("fee",fee);students.add(o);}else{old.put("name",name);old.put("fee",fee);}save();render();}catch(Exception ignored){}}).show();}
    private void paymentDialog(JSONObject s,int rem){EditText amount=new EditText(this);amount.setInputType(2);amount.setHint("টাকার পরিমাণ");amount.setText(String.valueOf(rem));new AlertDialog.Builder(this).setTitle("এই মাসে টাকা জমা").setMessage("বাকি: "+money(rem)).setView(amount).setNegativeButton("বাতিল",null).setPositiveButton("জমা",(d,w)->{try{int a=Integer.parseInt(amount.getText().toString());if(a<0)throw new Exception();payments(s).put(month,Math.min(num(s,"fee"),paid(s)+a));save();render();}catch(Exception e){toast("সঠিক পরিমাণ লিখুন");}}).show();}
    private void createBackup(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"tuition-backup-"+month+".json");startActivityForResult(i,CREATE_BACKUP);}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();try{if(req==CREATE_BACKUP){JSONArray a=new JSONArray();for(JSONObject s:students)a.put(s);JSONObject out=new JSONObject();out.put("app","Tuition Hisab Android");out.put("version",1);out.put("students",a);try(OutputStream os=getContentResolver().openOutputStream(uri)){os.write(out.toString(2).getBytes("UTF-8"));}toast("ব্যাকআপ সংরক্ষণ হয়েছে");}else if(req==OPEN_BACKUP){try(InputStream is=getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=is.read(buf))>0)out.write(buf,0,n);JSONObject obj=new JSONObject(out.toString("UTF-8"));JSONArray a=obj.getJSONArray("students");new AlertDialog.Builder(this).setMessage("বর্তমান তথ্যের জায়গায় ব্যাকআপের "+a.length()+" জনের তথ্য বসবে। চালিয়ে যাবেন?").setNegativeButton("না",null).setPositiveButton("হ্যাঁ",(d,w)->{students.clear();for(int j=0;j<a.length();j++)students.add(a.optJSONObject(j));save();render();toast("ব্যাকআপ ফিরিয়ে আনা হয়েছে");}).show();}}}catch(Exception e){toast("ফাইলটি পড়া বা লেখা যায়নি");}}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
