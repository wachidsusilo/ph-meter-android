package com.jjoe64.graphview.series;

/**
 * Listener for the tap event which will be
 * triggered when the user touches on a blank point.
 *
 * Use this in {@link com.jjoe64.graphview.series.BaseSeries#setOnBlankPointTapListener(OnBlankPointInterface)}
 *
 * @author wachidsusilo
 */
public interface OnBlankPointInterface {
    /**
     * gets called when the user touches on a blank point.
     *
     * @param series the corresponding series
     */
    void onTap(Series series);
}
