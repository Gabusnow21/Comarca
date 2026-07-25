package com.gabus.dev.comarca.ui.animations;

import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.transition.MaterialContainerTransform;

public class FragmentTransitionManager {

    public static void addContainerTransform(FragmentTransaction transaction,
                                              Fragment fragment,
                                              String transitionName) {
        MaterialContainerTransform transform = new MaterialContainerTransform();
        transform.setAllContainerColors(
                fragment.requireContext().getColor(com.google.android.material.R.color.design_default_color_surface));
        transform.setDuration(400);
        transform.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        fragment.setEnterTransition(transform);

        MaterialContainerTransform returnTransform = new MaterialContainerTransform();
        returnTransform.setAllContainerColors(
                fragment.requireContext().getColor(com.google.android.material.R.color.design_default_color_surface));
        returnTransform.setDuration(350);
        returnTransform.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        fragment.setReturnTransition(returnTransform);
    }

    public static void setupSharedElement(Fragment fragment,
                                           View sharedElement,
                                           String transitionName) {
        sharedElement.setTransitionName(transitionName);

        MaterialContainerTransform enterTransform = new MaterialContainerTransform();
        enterTransform.addTarget(sharedElement);
        enterTransform.setDuration(400);
        enterTransform.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        fragment.setSharedElementEnterTransition(enterTransform);

        MaterialContainerTransform returnTransform = new MaterialContainerTransform();
        returnTransform.addTarget(sharedElement);
        returnTransform.setDuration(350);
        returnTransform.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        fragment.setSharedElementReturnTransition(returnTransform);
    }

    public static Bundle createTransitionBundle(Fragment fromFragment, View sharedElement,
                                                 String transitionName) {
        Bundle args = new Bundle();
        args.putString(transitionName, transitionName);
        return args;
    }
}
