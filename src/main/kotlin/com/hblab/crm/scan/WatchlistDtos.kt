package com.hblab.crm.scan

import jakarta.validation.constraints.NotNull

data class WatchRequest(@field:NotNull val watched: Boolean)
