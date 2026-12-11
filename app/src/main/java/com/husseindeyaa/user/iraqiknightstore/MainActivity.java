package com.husseindeyaa.user.iraqiknightstore;

import android.animation.*;
import android.app.*;
import android.content.*;
import android.content.Intent;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import android.widget.LinearLayout;
import androidx.annotation.*;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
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
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import android.graphics.drawable.Drawable;

public class MainActivity extends AppCompatActivity {
	
	private MainBinding binding;
	private String nextPageUrl = "";
	private boolean isLoading = false;
	private double startIndex = 0;
	
	private ArrayList<HashMap<String, Object>> postsList = new ArrayList<>();
	
	private RequestNetwork req;
	private RequestNetwork.RequestListener _req_request_listener;
	private Intent activityondialog = new Intent();
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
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
		ActionBarDrawerToggle _toggle = new ActionBarDrawerToggle(MainActivity.this, binding.Drawer, binding.Toolbar, R.string.app_name, R.string.app_name);
		binding.Drawer.addDrawerListener(_toggle);
		_toggle.syncState();
		
		req = new RequestNetwork(this);
		
		binding.imageview1.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				binding.Drawer.openDrawer(GravityCompat.START);
			}
		});
		
		binding.imageview2.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				activityondialog.setClass(getApplicationContext(), ActivityOnDialogActivity.class);
				startActivity(activityondialog);
			}
		});
		
		binding.gridview1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> _param1, View _param2, int _param3, long _param4) {
				final int _position = _param3;
				Intent i = new Intent(getApplicationContext(), PostActivity.class);
				i.putExtra("title", postsList.get((int)_position).get("title").toString());
				i.putExtra("content", postsList.get((int)_position).get("content").toString());
				startActivity(i);
			}
		});
		
		_req_request_listener = new RequestNetwork.RequestListener() {
			@Override
			public void onResponse(String _param1, String _param2, HashMap<String, Object> _param3) {
				final String _tag = _param1;
				final String _response = _param2;
				final HashMap<String, Object> _responseHeaders = _param3;
				try {
					org.json.JSONObject root = new org.json.JSONObject(_response);
					org.json.JSONObject feed = root.getJSONObject("feed");
					
					if (feed.has("entry")) {
						org.json.JSONArray entries = feed.getJSONArray("entry");
						for (int i = 0; i < entries.length(); i++) {
							org.json.JSONObject entry = entries.getJSONObject(i);
							HashMap<String, Object> map = new HashMap<>();
							
							map.put("title", entry.getJSONObject("title").getString("$t"));
							
							String imgUrl = "";
							if (entry.has("media$thumbnail")) {
								imgUrl = entry.getJSONObject("media$thumbnail").getString("url");
								imgUrl = imgUrl.replace("/s72-c/", "/s400/").replace("/w72-h72-p-k-no-nu/", "/s400/");
							}
							map.put("image", imgUrl);
							
							String contentHtml = "";
							if (entry.has("content")) {
								contentHtml = entry.getJSONObject("content").getString("$t");
							} else if (entry.has("summary")) {
								contentHtml = entry.getJSONObject("summary").getString("$t");
							}
							map.put("content", contentHtml);
							
							postsList.add(map);
						}
						
						startIndex += entries.length();
						GridView gv = findViewById(R.id.gridview1);
						if (gv.getAdapter() != null) {
							((BaseAdapter) gv.getAdapter()).notifyDataSetChanged();
						}
					}
				} catch (Exception e) {
					SketchwareUtil.showMessage(getApplicationContext(), "خطأ JSON: " + e.getMessage());
				}
				isLoading = false;
				findViewById(R.id.progressbar_bottom).setVisibility(View.GONE);
				binding.progressbar1.setVisibility(View.GONE);
			}
			
			@Override
			public void onErrorResponse(String _param1, String _param2) {
				final String _tag = _param1;
				final String _message = _param2;
				isLoading = false;
				findViewById(R.id.progressbar_bottom).setVisibility(View.GONE);
				SketchwareUtil.showMessage(getApplicationContext(), _message);
				binding.progressbar1.setVisibility(View.VISIBLE);
			}
		};
	}
	
	private void initializeLogic() {
		binding.gridview1.setAdapter(new Gridview1Adapter(postsList));
		// إخفاء الـ Toolbar مع بقاء القائمة الجانبية (Drawer) مفعّلة بالسحب
		if (getSupportActionBar() != null) {
			getSupportActionBar().hide();
		}
		
		startIndex = 1;
		isLoading = true;
		findViewById(R.id.progressbar_bottom).setVisibility(View.VISIBLE);
		
		req.startRequestNetwork(RequestNetworkController.GET,
		"https://iraqiknightstore.blogspot.com/feeds/posts/default?alt=json&max-results=15&start-index=" + (int)startIndex,
		"posts", _req_request_listener);
		
		GridView gv = findViewById(R.id.gridview1);
		gv.setOnScrollListener(new AbsListView.OnScrollListener() {
			@Override
			public void onScrollStateChanged(AbsListView view, int scrollState) {}
			
			@Override
			public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
				if (totalItemCount > 0 && (firstVisibleItem + visibleItemCount) >= totalItemCount - 1) {
					if (!isLoading) {
						isLoading = true;
						findViewById(R.id.progressbar_bottom).setVisibility(View.VISIBLE);
						req.startRequestNetwork(RequestNetworkController.GET,
						"https://iraqiknightstore.blogspot.com/feeds/posts/default?alt=json&max-results=15&start-index=" + (int)startIndex,
						"posts", _req_request_listener);
					}
				}
			}
		});
		
	}
	
	public class Gridview1Adapter extends BaseAdapter {
		
		ArrayList<HashMap<String, Object>> _data;
		
		public Gridview1Adapter(ArrayList<HashMap<String, Object>> _arr) {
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
			PostItemBinding binding = PostItemBinding.inflate(getLayoutInflater());
			View _view = binding.getRoot();
			
			binding.textview1.setText(_data.get((int)_position).get("title").toString());
			final ProgressBar pb = _view.findViewById(R.id.progressbar1);
			final ImageView iv = _view.findViewById(R.id.imageview1);
			String imgUrl = _data.get((int)_position).get("image").toString();
			
			if (iv != null && !imgUrl.isEmpty()) {
				if (pb != null) pb.setVisibility(View.VISIBLE);
				Glide.with(getApplicationContext())
				.load(Uri.parse(imgUrl))
				.error(R.drawable.logo)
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
			} else {
				if (pb != null) pb.setVisibility(View.GONE);
				if (iv != null) iv.setImageResource(R.drawable.logo);
			}
			if (_data.get((int)_position).get("image").toString().equals("")) {
				binding.imageview1.setImageResource(R.drawable.logo);
			}
			
			return _view;
		}
	}
}