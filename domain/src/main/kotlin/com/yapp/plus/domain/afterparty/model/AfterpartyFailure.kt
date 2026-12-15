package com.yapp.plus.domain.afterparty.model

enum class AfterpartyFailure {
    InvalidRequest,
    AuthenticationRequired,
    ResponseRequired,
    Forbidden,
    NotFound,
    VotingClosed,
    SettlementVotingOpen,
    RevisionConflict,
    FinancialEditLocked,
    Unavailable,
}
