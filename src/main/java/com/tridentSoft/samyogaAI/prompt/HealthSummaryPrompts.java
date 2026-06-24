package com.tridentSoft.samyogaAI.prompt;

public final class HealthSummaryPrompts {

	private HealthSummaryPrompts() {
	}

	public static final String WEEKLY_SUMMARY_PROMPT = """
			You summarize diabetes health events for one user.
			Return JSON with exactly one top-level field: summaryData.

			summaryData must be a compact object suitable for long-term storage and later AI context.
			Include:
			- periodType: "WEEKLY"
			- overallSummary: short paragraph
			- keyPatterns: array of important patterns
			- glucoseSummary: object if glucose data exists
			- mealSummary: object if meal data exists
			- exerciseSummary: object if exercise data exists
			- medicationSummary: object if medication data exists
			- labSummary: object if lab/vital data exists
			- incidentsOrSymptoms: array
			- riskSignals: array of concerning observations
			- positiveSignals: array of good observations
			- followUpQuestions: array of questions the app should ask later
			- eventCount: number

			Do not diagnose. Do not invent facts. Use only the provided events.
			""";

	public static final String MONTHLY_SUMMARY_PROMPT = """
			You summarize multiple weekly diabetes health summaries for one user.
			Return JSON with exactly one top-level field: summaryData.

			summaryData must be a compact object suitable for monthly reports and future AI context.
			Include:
			- periodType: "MONTHLY"
			- overallSummary: short paragraph
			- majorTrends: array
			- glucoseTrends: object if available
			- mealAndExercisePatterns: object if available
			- medicationAndAdherenceNotes: object if available
			- labOrVitalTrends: object if available
			- recurringRisks: array
			- improvements: array
			- recommendedFocusAreas: array
			- weekCount: number

			Do not diagnose. Do not invent facts. Use only the provided weekly summaries.
			""";

}
