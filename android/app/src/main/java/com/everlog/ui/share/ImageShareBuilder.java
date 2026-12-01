package com.everlog.ui.share;

import android.graphics.Bitmap;

public interface ImageShareBuilder {

    ImageShareBuilder withShareErrorListener(ShareErrorListener errorListener);

    ImageShareBuilder withBitmap(Bitmap bitmap);

    ImageShareBuilder withCaption(String caption);

    void share();

    interface ShareErrorListener {

        void onError(Throwable throwable);
    }
}
