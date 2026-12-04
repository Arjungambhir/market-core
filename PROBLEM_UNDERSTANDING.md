# Problem Understanding

## Summary

MarketCore is an in-memory CLI marketplace where registered users can create item listings, look up listings by ID, browse a category sorted by price or creation time, delete their own listings, and query the top category across the platform.

Commands are read line by line from `STDIN`, and all responses (including error messages) go to `STDOUT`, never `STDERR`.

## Entities and Rules

- **User**: Identified by `username`, which is globally unique and case-insensitive (`User1` and `user1` are the same user). Only registered users can use marketplace operations.
- **Listing**: Belongs to one user and one category, with a generated ID (`100001`, `100002`, ...), `title`, `description`, `price`, `category`, owner `username`, and `created_at` timestamp (`yyyy-MM-dd HH:mm:ss`). Update is not required.
- **Category**: Grouping of active listings that can be queried sorted by `price` or `created_at` (`asc` or `dsc`).

Main rules:
1. Any registered user can read any listing (`GET_LISTING`) or category (`GET_CATEGORY`).
2. Only the listing creator can delete a listing (`DELETE_LISTING`).
3. `GET_TOP_CATEGORY` considers all active listings across the marketplace (not just the caller's) and is expected to be read-heavy, so lookups should be fast.

## Commands and Output Formats

Multi-word arguments such as titles and descriptions are wrapped in single quotes (`'...'`).

- `REGISTER <username>`
  - `Success`
  - `Error - user already existing`
- `CREATE_LISTING <username> <title> <description> <price> <category>`
  - `<listing_id>`
  - `Error - unknown user`
- `DELETE_LISTING <username> <listing_id>`
  - `Success`
  - `Error - listing does not exist`
  - `Error - listing owner mismatch`
  - `Error - unknown user`
- `GET_LISTING <username> <listing_id>`
  - `<title>|<description>|<price>|<created_at>|<category>|<username>`
  - `Error - not found`
  - `Error - unknown user`
- `GET_CATEGORY <username> <category> {sort_price|sort_time} {asc|dsc}`
  - `<title>|<description>|<price>|<created_at>|<category>|<username>` (one line per listing)
  - `Error - category not found`
  - `Error - unknown user`
- `GET_TOP_CATEGORY <username>`
  - `<category_name>`
  - `Error - unknown user`
  - `Error - category not found` (when no listings exist)

## Assumptions and Edge Cases

Several details in `problem.pdf` are underspecified or inconsistent between sections, so the implementation uses these rules:

- **`GET_CATEGORY` output fields**: Page 3 omits `|<category>|<username>` in the template, whereas Pages 4 and 5 (Example Flow and Expected STDOUT) include both fields. We follow Pages 4 and 5 so listing output is consistent across `GET_LISTING` and `GET_CATEGORY`.
- **Interactive `# ` prompt**: Page 4 mentions showing `# ` before reading input, while Page 5's `Expected STDOUT` does not include `# `. We print `# ` when `System.console() != null` and omit it when `STDIN` is piped (`--prompt` and `--no-prompt` override this if needed).
- **`DELETE_LISTING` user validation**: Page 3 omits `Error - unknown user` under `DELETE_LISTING`, even though Page 2 states only registered users can buy or sell. We authenticate the user first across all commands before checking listing existence or ownership.
- **`GET_TOP_CATEGORY` tie-breaking**: In Page 5's example, after `100003` (`Sports`) is deleted, `Sports` (`100002`) and `Electronics` (`100001`) tie at 1 listing each, and `GET_TOP_CATEGORY` returns `Sports`. Ties break by highest active `listingId` in the category, then category name descending, which matches the example.
- **Empty categories**: Deleting the last listing in a category removes it from active indexes, so subsequent `GET_CATEGORY` queries return `Error - category not found`. Calling `GET_TOP_CATEGORY` on an empty marketplace also returns `Error - category not found`.
- **Category case sensitivity**: Unlike usernames, category names are matched case-sensitively.
- **Deterministic sorting**: Listings created in the same second or sharing the same price are ordered deterministically using `createdAt` followed by `listingId`.
- **Price formatting and bad input**: Prices are stored as non-negative `BigDecimal` values and formatted without trailing zeros (`1000` prints as `1000`, `10.50` prints as `10.5`). Blank lines are ignored; malformed syntax, unclosed quotes, invalid numbers, or unknown commands print `Error - invalid command: ...` to `STDOUT` and continue reading.
- **JDK & build tool**: Targets Java 21 LTS and Maven (allowed by `problem.pdf` when documented in `README.md`), with no third-party runtime dependencies.
