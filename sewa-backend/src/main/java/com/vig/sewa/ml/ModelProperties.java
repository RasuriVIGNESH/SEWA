package com.vig.sewa.ml;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="sewa.model")
public record ModelProperties(double threshold, double minCompleteness) {}
