package br.com.mechcontrol;
import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.webkit.*;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
  WebView web;
  static final int VOICE_REQ=77;
  @Override public void onCreate(Bundle b){super.onCreate(b);
    web=new WebView(this); setContentView(web);
    WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setDatabaseEnabled(true);
    web.setWebChromeClient(new WebChromeClient());
    web.addJavascriptInterface(new Object(){
      @JavascriptInterface public void startVoiceSearch(){runOnUiThread(()->beginVoice());}
    },"AndroidBridge");
    web.loadUrl("file:///android_asset/index.html");
  }
  void beginVoice(){
    if(!SpeechRecognizer.isRecognitionAvailable(this)){Toast.makeText(this,"Reconhecimento de voz indisponível neste aparelho",Toast.LENGTH_LONG).show();return;}
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},VOICE_REQ);return;}
    launchVoice();
  }
  void launchVoice(){
    Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR"); i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Fale o material ou equipamento");
    try{startActivityForResult(i,VOICE_REQ);}catch(Exception e){Toast.makeText(this,"Não foi possível iniciar o microfone",Toast.LENGTH_SHORT).show();}
  }
  @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==VOICE_REQ&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)launchVoice();}
  @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==VOICE_REQ&&c==RESULT_OK&&d!=null){ArrayList<String>a=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){String q=a.get(0).replace("\\","\\\\").replace("'","\\'");web.evaluateJavascript("window.setVoiceQuery && window.setVoiceQuery('"+q+"')",null);}}}
  @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
}