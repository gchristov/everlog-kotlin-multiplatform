package com.everlog.android.exercise.create;

import com.everlog.android.common.kotlin.di.SignedIn;
import com.everlog.android.common.kotlin.di.GraphOwnerKt;
import com.everlog.android.exercise.ExerciseGraph;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;

import com.everlog.android.exercise.data.model.ExerciseDto;
import com.everlog.android.common.mvp.activity.BaseActivity;
import com.everlog.android.common.mvp.activity.BaseActivityPresenter;
import com.everlog.android.exercise.ExerciseExtras;
import com.everlog.android.exercise.ExerciseScreenNames;
import com.everlog.android.exercise.R;
import com.everlog.android.exercise.databinding.ActivityExerciseCreateBinding;
import com.imagepick.ImagePickerContract;
import com.imagepick.ImagePickerOptions;
import com.imagepick.ImagePickerResult;
import com.jakewharton.rxbinding.view.RxView;
import com.jakewharton.rxbinding.widget.RxAdapterView;
import com.jakewharton.rxbinding.widget.RxTextView;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import rx.Observable;
import rx.subjects.PublishSubject;

public class CreateExerciseActivity extends BaseActivity implements MvpViewCreateExercise {

    // Opened for a result: the saved exercise's uuid, in ExerciseExtras.EXERCISE_UUID
    public static final int REQUEST_CODE = 5;

    public static Intent editIntent(Context context, @Nullable ExerciseDto exercise) {
        Intent intent = new Intent(context, CreateExerciseActivity.class);
        if (exercise != null) {
            intent.putExtra(ExerciseExtras.EXERCISE, exercise);
        }
        return intent;
    }

    public static Intent createIntent(Context context, @Nullable String name) {
        Intent intent = new Intent(context, CreateExerciseActivity.class);
        if (name != null) {
            intent.putExtra(ExerciseExtras.EXERCISE_NAME, name);
        }
        return intent;
    }

    private ActivityExerciseCreateBinding binding;
    private PresenterCreateExercise mPresenter;
    private PublishSubject<ImagePickerResult> imagePickerSubject;

    private final ActivityResultLauncher<ImagePickerOptions> imagePickerLauncher = registerForActivityResult(new ImagePickerContract(), result -> {
        if (imagePickerSubject != null) {
            imagePickerSubject.onNext(result);
        }
    });

    @Override
    public void onActivityCreated() {
        setupTopBar();
        setupSpinner();
    }

    @Override
    public SignedIn signedIn() {
        return GraphOwnerKt.appGraph(this, ExerciseGraph.class).getSignedIn();
    }

    @NotNull
    @Override
    public String getAnalyticsScreenName() {
        return ExerciseScreenNames.CREATE;
    }

    @Override
    public int getLayoutResId() {
        return 0;
    }

    @Override
    public View getBindingView() {
        binding = ActivityExerciseCreateBinding.inflate(getLayoutInflater());
        return binding.getRoot();
    }

    @Nullable
    @Override
    public BaseActivityPresenter getPresenter() {
        return mPresenter;
    }

    @Override
    public ExerciseDto getItemToEdit() {
        return (ExerciseDto) getIntent().getSerializableExtra(ExerciseExtras.EXERCISE);
    }

    @Override
    public String getNameToCreate() {
        return getIntent().getStringExtra(ExerciseExtras.EXERCISE_NAME);
    }

    @Override
    public String getExerciseName() {
        return binding.exerciseName.getText().toString().trim();
    }

    @Override
    public Observable<Void> onClickSave() {
        return RxView.clicks(binding.includeToolbar.saveBtn);
    }

    @Override
    public Observable<Integer> onCategoryChanged() {
        return RxAdapterView.itemSelections(binding.categorySpinner);
    }

    @Override
    public Observable<CharSequence> onNameChanged() {
        return RxTextView.textChanges(binding.exerciseName);
    }

    @Override
    public Observable<Void> onClickImage() {
        return RxView.clicks(binding.exerciseImg);
    }

    @Override
    public void loadExerciseDetails(ExerciseDto exercise, int selectedCategoryIndex) {
        // A new exercise can start with a name, so the title follows whether one was passed to edit
        getSupportActionBar().setTitle(getItemToEdit() == null ? R.string.create_exercise_title_new : R.string.create_exercise_title_edit);
        binding.exerciseName.setText(exercise.getName());
        binding.exerciseImg.applyMask(com.everlog.android.common.design.R.drawable.mask_square);
        binding.categorySpinner.setSelection(selectedCategoryIndex + 1); // Account for extra None type.
        setExerciseImage(exercise);
    }

    @Override
    public void setExerciseImage(ExerciseDto exercise) {
        binding.exerciseImg.setExercise(exercise.getName(), exercise.getImageUrl());
        binding.photoPrompt.setVisibility(exercise.getImageUrl() != null ? View.GONE : View.VISIBLE);
    }

    @Override
    public int getSelectedCategoryIndex() {
        return binding.categorySpinner.getSelectedItemPosition() - 1; // Account for extra None type.
    }

    @Override
    public Observable<ImagePickerResult> showImagePicker(ImagePickerOptions options) {
        imagePickerSubject = PublishSubject.create();
        imagePickerLauncher.launch(options);
        return imagePickerSubject;
    }

    // Setup

    @Override
    public void setupPresenter() {
        ExerciseGraph graph = GraphOwnerKt.appGraph(this, ExerciseGraph.class);
        mPresenter = new PresenterCreateExercise(graph.getUserSession(), graph.getExerciseRepository(), graph.getExerciseImageStorage(), graph.getExerciseCopies(), graph.getAnalytics(), graph.getNavigator());
    }

    private void setupTopBar() {
        binding.includeToolbar.toolbar.setNavigationIcon(com.everlog.android.common.design.R.drawable.ic_clear_white);
        setSupportActionBar(binding.includeToolbar.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("");

        View appBar = (View) binding.includeToolbar.toolbar.getParent();
        ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.exercise_category_titles_with_none, R.layout.view_spinner_row);
        adapter.setDropDownViewResource(com.everlog.android.common.mvp.R.layout.view_spinner_row_dropdown);
        ViewCompat.setBackgroundTintList(binding.categorySpinner, ColorStateList.valueOf(ContextCompat
                .getColor(this, com.everlog.android.common.design.R.color.gray_3)));
        binding.categorySpinner.setAdapter(adapter);
    }
}
