package com.abdullah.foodrecipeapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.service.PushNotificationAdapter;
import java.util.Collections;
import java.util.List;

/** Shows the messages that the app sent to the logged-in user (newest first). */
public class NotificationsActivity extends BaseActivity {

    private User user;
    private ListView list;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = getContainer().getSession().getCurrentUser().orElse(null);
        if (user == null) {
            openLogin();
            return;
        }
        setContentView(R.layout.activity_notifications);
        setupToolbar(findViewById(R.id.toolbar), "Notifications", true);
        list = findViewById(R.id.notificationList);
        emptyText = findViewById(R.id.emptyText);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (user == null) {
            return;
        }
        String token = PushNotificationAdapter.deviceTokenFor(user.getUserId());
        List<String> messages = getContainer().getPushClient().getMessages(token);
        Collections.reverse(messages);
        list.setAdapter(new ArrayAdapter<>(this, R.layout.item_notification,
                R.id.notificationText, messages));
        emptyText.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
    }
}