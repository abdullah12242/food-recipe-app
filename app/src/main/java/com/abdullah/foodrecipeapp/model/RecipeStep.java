package com.abdullah.foodrecipeapp.model;

/** One numbered cooking step with an optional timer. */
public class RecipeStep {

    private final int stepNo;
    private final String instruction;
    private final int timerSeconds;

    /**
     * Creates a step.
     *
     * @param stepNo       position of the step, starting at 1
     * @param instruction  what to do, not blank
     * @param timerSeconds timer length, 0 means no timer
     */
    public RecipeStep(int stepNo, String instruction, int timerSeconds) {
        if (stepNo < 1 || instruction == null || instruction.trim().isEmpty()
                || timerSeconds < 0) {
            throw new IllegalArgumentException("Invalid recipe step");
        }
        this.stepNo = stepNo;
        this.instruction = instruction;
        this.timerSeconds = timerSeconds;
    }

    /** @return the step number */
    public int getStepNo() {
        return stepNo;
    }

    /** @return the instruction text */
    public String getInstruction() {
        return instruction;
    }

    /** @return timer in seconds, 0 if none */
    public int getTimerSeconds() {
        return timerSeconds;
    }
}