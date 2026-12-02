package com.liskovsoft.smartyoutubetv2.common.app.presenters.settings;

import android.content.Context;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.sharedutils.helpers.MessageHelpers;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.BrowseSection;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;
import com.liskovsoft.smartyoutubetv2.common.prefs.MovieData;
import com.liskovsoft.smartyoutubetv2.common.utils.SimpleEditDialog;

import java.util.ArrayList;
import java.util.List;

public class MovieSettingsPresenter extends BasePresenter<Void> {
    private boolean mIsChanged;

    private MovieSettingsPresenter(Context context) {
        super(context);
    }

    public static MovieSettingsPresenter instance(Context context) {
        return new MovieSettingsPresenter(context);
    }

    public void show() {
        AppDialogPresenter dialog = AppDialogPresenter.instance(getContext());
        MovieData data = MovieData.instance(getContext());

        for (String name : data.getCategories()) {
            dialog.appendSingleSwitch(UiOptionItem.from(name, option -> {
                data.setEnabled(name, option.isSelected());
                mIsChanged = true;
            }, data.isEnabled(name)));
        }

        dialog.appendSingleButton(UiOptionItem.from(getContext().getString(R.string.movie_category_add), option -> {
            dialog.closeDialog();
            SimpleEditDialog.show(getContext(), getContext().getString(R.string.movie_category_add), null, newValue -> {
                if (!data.addCategory(newValue)) {
                    MessageHelpers.showMessage(getContext(), R.string.movie_category_exists);
                    return false;
                }
                refreshMovies();
                return true;
            });
        }));

        List<OptionItem> removeItems = new ArrayList<>();

        for (String name : data.getCategories()) {
            removeItems.add(UiOptionItem.from(name, option -> {
                data.removeCategory(name);
                mIsChanged = true;
                dialog.closeDialog();
            }));
        }

        dialog.appendRadioCategory(getContext().getString(R.string.movie_category_remove), removeItems);

        dialog.showDialog(getContext().getString(R.string.movie_categories), () -> {
            if (mIsChanged) {
                mIsChanged = false;
                refreshMovies();
            }
        });
    }

    private void refreshMovies() {
        BrowsePresenter presenter = BrowsePresenter.instance(getContext());
        BrowseSection section = presenter.getCurrentSection();

        if (presenter.getView() != null && section != null && section.getId() == MediaGroup.TYPE_MOVIES) {
            presenter.refresh(false);
        }
    }
}
