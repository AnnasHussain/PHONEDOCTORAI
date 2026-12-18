private void addAdviceCard(OfflineSmartAdvisor.Advice advice) {
    View cardView = getLayoutInflater().inflate(
            R.layout.item_advice_card,
            binding.llRecommendations,
            false
    );

    TextView title = cardView.findViewById(R.id.tvAdviceTitle);
    TextView desc = cardView.findViewById(R.id.tvAdviceDesc);
    TextView metric = cardView.findViewById(R.id.tvEvidenceMetric);
    TextView rootCause = cardView.findViewById(R.id.tvEvidenceRootCause);

    View indicator = cardView.findViewById(R.id.statusIndicator);
    View btnFix = cardView.findViewById(R.id.btnFix);

    title.setText(advice.title);
    desc.setText(advice.description);

    metric.setText(String.format(
            "Observed: %s (Threshold: %s)",
            advice.observedMetric,
            advice.referenceThreshold
    ));

    rootCause.setText(String.format(
            "Probable Cause: %s",
            advice.rootCause
    ));

    int color = ContextCompat.getColor(
            requireContext(),
            R.color.status_optimal
    );

    if ("WARNING".equalsIgnoreCase(advice.severity)) {
        color = ContextCompat.getColor(
                requireContext(),
                R.color.status_warning
        );
    } else if ("CRITICAL".equalsIgnoreCase(advice.severity)) {
        color = ContextCompat.getColor(
                requireContext(),
                R.color.status_critical
        );
    }

    indicator.setBackgroundColor(color);

    if (!"NONE".equals(advice.actionType)) {
        btnFix.setVisibility(View.VISIBLE);
        btnFix.setOnClickListener(v ->
                handleFixAction(advice.actionType)
        );
    }

    binding.llRecommendations.addView(cardView);
}
