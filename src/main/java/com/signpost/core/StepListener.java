package com.signpost.core;

/** Receives each step while a solver runs. */
public interface StepListener {
    void onStep(StepEvent event);
}
