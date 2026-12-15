package com.fincarefrontend.transfers;

import com.fincarefrontend.Language;
import com.fincarefrontend.Session;
import com.fincarefrontend.api.BankApi;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class TransferService {

    private final BankApi api;

    public TransferService(BankApi api) {
        this.api = api;
    }

    public List<Transfer> load(long accountId) throws Exception {
        return api.getList("transfers/account/" + accountId, Transfer.class);
    }

    public Transfer send(TransferRequest request) throws Exception {
        return api.request("POST", "transfers", request, Transfer.class);
    }

    public Transfer deposit(DepositRequest request, long adminAccountId) throws Exception {
        return api.request("POST", "transfers/deposit?adminAccountId=" + adminAccountId, request, Transfer.class);
    }

    public static List<Transfer> sorted(List<Transfer> transfers) {
        return transfers.stream().sorted(Comparator.comparing((Transfer transfer) -> {
            Instant created = transfer.createdAt();
            return created == null ? Instant.EPOCH : created;
        }).reversed()).toList();
    }

    public static String date(Transfer transfer) {
        Instant created = transfer.createdAt();

        if (created == null)
            return "—";

        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault()).format(created);
    }

    public static String counterparty(Transfer transfer, Session session) {
        if (session.account == null)
            return "—";

        if (transfer.deposit())
            return Language.text("Bank deposit");

        Long sender = transfer.senderAccountId();
        Long other = Objects.equals(sender, session.account.id()) ? transfer.recipientAccountId() : sender;

        if (session.user == null)
            return "—";

        for (var account : session.accounts)
            if (Objects.equals(account.id(), other))
                return session.user.fullName();

        for (var beneficiary : session.recipients) {
            if (Objects.equals(beneficiary.targetAccountId(), other))
                return beneficiary.nickname();
        }

        return Language.text("Unsaved counterparty");
    }

    public static String amount(Transfer transfer, Session session) {
        if (session.account == null)
            return "—";

        Long selected = session.account.id();
        Long sender = transfer.senderAccountId();
        Long recipient = transfer.recipientAccountId();
        boolean incoming = Objects.equals(recipient, selected) && !Objects.equals(sender, selected);
        BigDecimal amount = incoming ? transfer.destinationAmount() : transfer.sourceAmount();

        if (amount == null)
            return "—";

        BigDecimal value = amount.stripTrailingZeros();
        String formatted = value.setScale(Math.max(2, value.scale())).toPlainString();
        String currency = session.account.currency() == null ? "" : session.account.currency().name();

        return (formatted + " " + currency).strip();
    }

    public record TransferRequest(
            Long senderAccountId,
            Long recipientAccountId,
            BigDecimal sourceAmount,
            String referenceMessage
    ) {
    }

    public record DepositRequest(Long recipientAccountId, BigDecimal amount) {
    }
}
