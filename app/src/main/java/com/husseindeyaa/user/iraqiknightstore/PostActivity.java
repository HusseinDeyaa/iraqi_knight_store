package com.husseindeyaa.user.iraqiknightstore;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ListView;
import androidx.annotation.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.appbar.AppBarLayout;
import com.husseindeyaa.user.iraqiknightstore.databinding.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.*;
import org.json.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import android.graphics.drawable.Drawable;

public class PostActivity extends AppCompatActivity {
	
	private PostBinding binding;
	
	private ArrayList<HashMap<String, Object>> contentList = new ArrayList<>();
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = PostBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		
		MobileAds.initialize(this);
		
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		setSupportActionBar(binding.Toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		binding.Toolbar.setNavigationOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _v) {
				onBackPressed();
			}
		});
	}
	
	private void initializeLogic() {
		binding.listview1.setAdapter(new Listview1Adapter(contentList));
		setTitle(getIntent().getStringExtra("title"));
		String html = getIntent().getStringExtra("content");
		
		if (html != null && !html.isEmpty()) {
			Document doc = Jsoup.parse(html);
			for (Element el : doc.body().getAllElements()) {
				String tag = el.tagName();
				HashMap<String, Object> map = new HashMap<>();
				
				if (tag.equals("img")) {
					String src = el.absUrl("data-src");
					if (src.isEmpty() || src.startsWith("data:")) src = el.attr("src");
					if (!src.isEmpty()) {
						map.put("type", "image");
						map.put("value", src);
						contentList.add(map);
					}
				} else if (tag.equals("iframe") || tag.equals("video")) {
					String vidUrl = el.attr("src");
					if (!vidUrl.isEmpty()) {
						map.put("type", "video");
						map.put("text", "▶ مشاهدة الفيديو");
						map.put("value", vidUrl);
						contentList.add(map);
					}
				} else if (tag.equals("a")) {
					String href = el.attr("href");
					String linkText = el.text().trim();
					if (!href.isEmpty() && !linkText.isEmpty()) {
						map.put("type", "link");
						map.put("text", "🔗 " + linkText);
						map.put("value", href);
						contentList.add(map);
					}
				} else {
					String own = el.ownText().trim();
					if (!own.isEmpty()) {
						map.put("type", "text");
						map.put("value", own);
						contentList.add(map);
					}
				}
			}
			ListView lv = findViewById(R.id.listview1);
			if (lv.getAdapter() != null) {
				((BaseAdapter) lv.getAdapter()).notifyDataSetChanged();
			}
		}
	}
	
	public class Listview1Adapter extends BaseAdapter {
		
		ArrayList<HashMap<String, Object>> _data;
		
		public Listview1Adapter(ArrayList<HashMap<String, Object>> _arr) {
			_data = _arr;
		}
		
		@Override
		public int getCount() {
			return _data.size();
		}
		
		@Override
		public HashMap<String, Object> getItem(int _index) {
			return _data.get(_index);
		}
		
		@Override
		public long getItemId(int _index) {
			return _index;
		}
		
		@Override
		public View getView(final int _position, View _v, ViewGroup _container) {
			ContentItemBinding binding = ContentItemBinding.inflate(getLayoutInflater());
			View _view = binding.getRoot();
			
			try {
				TextView tv = _view.findViewById(R.id.textview1);
				ImageView iv = _view.findViewById(R.id.imageview1);
				Button btn = _view.findViewById(R.id.button1);
				final ProgressBar pb = _view.findViewById(R.id.progressbar1);
				
				HashMap<String, Object> item = contentList.get((int)_position);
				String type = item.containsKey("type") && item.get("type") != null ? item.get("type").toString() : "";
				String val = item.containsKey("value") && item.get("value") != null ? item.get("value").toString() : "";
				
				if (tv != null) tv.setVisibility(View.GONE);
				if (iv != null) iv.setVisibility(View.GONE);
				if (btn != null) btn.setVisibility(View.GONE);
				if (pb != null) pb.setVisibility(View.GONE);
				
				if (type.equals("text") && tv != null) {
					tv.setVisibility(View.VISIBLE);
					tv.setText(val);
					
				} else if (type.equals("image") && iv != null) {
					iv.setVisibility(View.VISIBLE);
					if (!val.isEmpty()) {
						if (pb != null) pb.setVisibility(View.VISIBLE);
						Glide.with(getApplicationContext())
						.load(Uri.parse(val))
						.listener(new RequestListener<Drawable>() {
							@Override
							public boolean onLoadFailed(GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
								if (pb != null) {
									pb.post(new Runnable() {
										@Override
										public void run() { pb.setVisibility(View.GONE); }
									});
								}
								return false;
							}
							@Override
							public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
								if (pb != null) {
									pb.post(new Runnable() {
										@Override
										public void run() { pb.setVisibility(View.GONE); }
									});
								}
								return false;
							}
						})
						.into(iv);
					}
					
				} else if ((type.equals("link") || type.equals("video")) && btn != null) {
					btn.setVisibility(View.VISIBLE);
					String btnText = item.containsKey("text") && item.get("text") != null ? item.get("text").toString() : "فتح الرابط";
					btn.setText(btnText);
					final String url = val;
					btn.setOnClickListener(new View.OnClickListener() {
						@Override
						public void onClick(View v) {
							if (!url.isEmpty()) {
								Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
								startActivity(i);
							}
						}
					});
				}
			} catch (Exception e) {
				SketchwareUtil.showMessage(getApplicationContext(), "خطأ: " + e.toString());
			}
			if (false) {
				
			}
			
			return _view;
		}
	}
}