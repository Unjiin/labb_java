package org.example.journal;

import java.time.LocalDate;

record Loan(LocalDate date, String reader, String author, String title, int days) {}
