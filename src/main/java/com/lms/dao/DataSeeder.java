package com.lms.dao;

import com.lms.model.Book;
import com.lms.model.Member;
import com.lms.model.Transaction;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DataSeeder {

    public static void seed() throws SQLException {
        BookDAO bookDAO = new BookDAO();
        MemberDAO memberDAO = new MemberDAO();
        TransactionDAO txnDAO = new TransactionDAO();

        if (bookDAO.countAll() > 0) return;

        // Books
        Book[] books = {
            new Book("The Elements Manual", "Adam Charles", "978-1-3414-8", "Resources Theory", "Available", LocalDate.of(2023, 10, 12)),
            new Book("Towards a New Architecture", "Le Corbusier", "978-0-1463-2", "Architectural Analysis", "Borrowed", LocalDate.of(2019, 2, 5)),
            new Book("Grid Systems in Graphic Design", "Josef Muller-Brockmann", "978-3-7212-6", "Technical Drafting", "Reserved", LocalDate.of(2017, 11, 3)),
            new Book("Delirious New York", "Rem Koolhaas", "978-1-8859-4", "Architectural History", "Overdue", LocalDate.of(2020, 6, 15)),
            new Book("The Philosophy of Architecture", "Roger Scruton", "978-0-6911-7", "Architectural Analysis", "Available", LocalDate.of(2021, 3, 22)),
            new Book("Principles of Legal History", "Sir Frederick Pollock", "978-1-5849-3", "Legal Studies", "Available", LocalDate.of(2018, 9, 10)),
            new Book("Aesthetic Modernism Vol. 2", "Clara Whitfield", "978-0-2284-1", "Art History", "Borrowed", LocalDate.of(2022, 1, 8)),
            new Book("The Modern Ideal Metropolis", "Hans Richter", "978-3-9067-5", "Urban Planning", "Borrowed", LocalDate.of(2019, 7, 14)),
            new Book("Structural Symmetry", "David Thompson", "978-0-4721-8", "Engineering", "Overdue", LocalDate.of(2020, 4, 30)),
            new Book("The Archival Ideal", "Margaret Cole", "978-1-7364-2", "Library Science", "Borrowed", LocalDate.of(2021, 11, 25)),
            new Book("Digital Typography", "Donald Knuth", "978-1-5750-2", "Computer Science", "Available", LocalDate.of(2023, 5, 18)),
            new Book("A Pattern Language", "Christopher Alexander", "978-0-1950-1", "Architecture", "Available", LocalDate.of(2018, 8, 7)),
            new Book("The Design of Everyday Things", "Don Norman", "978-0-4650-6", "Design Theory", "Reserved", LocalDate.of(2022, 12, 1)),
            new Book("Thinking, Fast and Slow", "Daniel Kahneman", "978-0-3742-7", "Psychology", "Available", LocalDate.of(2023, 2, 14)),
            new Book("Introduction to Algorithms", "Thomas Cormen", "978-0-2620-3", "Computer Science", "Borrowed", LocalDate.of(2019, 10, 20)),
        };
        for (Book b : books) bookDAO.insert(b);

        // Members
        Member[] members = {
            new Member("MMC-2024-001", "Julien Thorne", "Research Associate", "j.thorne@brooklit.edu", LocalDate.of(2024, 3, 12), "Active"),
            new Member("MMC-2025-002", "Aria Sterling", "Archivist", "aria.s@archive.org", LocalDate.of(2019, 2, 5), "Active"),
            new Member("MMC-2023-003", "Eleanor Vance", "Historian", "e.vance@historica.edu", LocalDate.of(2023, 6, 18), "Active"),
            new Member("MMC-2024-004", "Victor Butterworth", "Legal Scholar", "v.butter@lawlib.org", LocalDate.of(2024, 1, 9), "Active"),
            new Member("MMC-2023-005", "Amanda Clarke", "Art Curator", "a.clarke@museum.net", LocalDate.of(2023, 8, 22), "Active"),
            new Member("MMC-2022-006", "Elena Novak", "Urban Planner", "e.novak@cityplan.gov", LocalDate.of(2022, 4, 15), "Active"),
            new Member("MMC-2024-007", "Sarah Draper", "Librarian", "s.draper@publib.edu", LocalDate.of(2024, 5, 1), "Active"),
            new Member("MMC-2021-008", "Marcus Chen", "Professor", "m.chen@university.edu", LocalDate.of(2021, 9, 3), "Inactive"),
        };
        for (Member m : members) memberDAO.insert(m);

        // Transactions
        LocalDateTime now = LocalDateTime.now();

        // Eleanor borrows Philosophy of Architecture - today
        txnDAO.insert(new Transaction(3, 5, "Borrow", now.minusHours(6),
                LocalDate.now().plusDays(14), "Active"));

        // Victor returns Principles of Legal History - today
        txnDAO.insert(new Transaction(4, 6, "Return", now.minusHours(8),
                null, "Returned"));

        // Amanda borrows Aesthetic Modernism - yesterday
        txnDAO.insert(new Transaction(5, 7, "Borrow", now.minusDays(1).minusHours(4),
                LocalDate.now().plusDays(13), "Active"));

        // Elena borrows Modern Ideal Metropolis - overdue
        txnDAO.insert(new Transaction(6, 8, "Borrow", LocalDateTime.of(2023, 10, 10, 14, 30),
                LocalDate.of(2023, 10, 24), "Overdue"));

        // Julien borrows Structural Symmetry - overdue
        txnDAO.insert(new Transaction(1, 9, "Borrow", LocalDateTime.of(2023, 10, 1, 9, 15),
                LocalDate.of(2023, 10, 15), "Overdue"));

        // Sarah borrows The Archival Ideal
        txnDAO.insert(new Transaction(7, 10, "Borrow", LocalDateTime.of(2023, 10, 19, 11, 0),
                LocalDate.of(2023, 11, 2), "Active"));

        // Le Corbusier book borrowed
        txnDAO.insert(new Transaction(2, 2, "Borrow", LocalDateTime.of(2024, 1, 5, 10, 0),
                LocalDate.now().plusDays(7), "Active"));

        // Introduction to Algorithms borrowed
        txnDAO.insert(new Transaction(8, 15, "Borrow", LocalDateTime.of(2024, 2, 10, 16, 0),
                LocalDate.now().plusDays(5), "Active"));
    }
}
