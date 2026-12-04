package com.quietgrid.cli.arrowescape

internal val RING_SILHOUETTE: ArrowEscapeSilhouette = parseArrowEscapeSilhouettes(
    """
    [{"id":"ring","name":"Ring","width":100,"height":50,"minRows":6,"shapes":[
      {"type":"ellipse","x":50,"y":25,"rx":48,"ry":24},
      {"type":"circle","x":50,"y":25,"r":12,"cut":true},
      {"type":"circle","x":97,"y":2,"r":1.5}
    ]}]
    """.trimIndent(),
).single()
