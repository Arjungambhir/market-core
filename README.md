# MarketCore

In-memory CLI marketplace written in Java 21 LTS using Maven and the Java standard library.

See [PROBLEM_UNDERSTANDING.md](PROBLEM_UNDERSTANDING.md) for requirement notes, command specs, and edge-case assumptions.

Repository: https://github.com/Arjungambhir/market-core

## Prerequisites

- Java 21 LTS (`--release 21`) - https://adoptium.net/temurin/releases/?version=21
- Apache Maven 3.9.15 - https://maven.apache.org/download.cgi
- JUnit 5.11.4 (`test` scope only)

## Project Layout

- `src/main/java/com/arjun/marketplace/MarketCore.java` - entry point and dependency wiring
- `src/main/java/com/arjun/marketplace/cli/` - input tokenizer, command types, dispatcher, formatter, and STDIN/STDOUT loop
- `src/main/java/com/arjun/marketplace/domain/` - `User`, `Listing`, `SortField`, `SortOrder`
- `src/main/java/com/arjun/marketplace/exception/` - domain and validation exceptions mapped to `STDOUT` messages
- `src/main/java/com/arjun/marketplace/repository/` - in-memory stores, per-category sorted buckets, and top-category index
- `src/main/java/com/arjun/marketplace/service/` - user registration/auth, listing rules, and comparators
- `src/test/java/com/arjun/marketplace/` - unit and CLI integration tests

## Build

Compile, run all tests, and build `target/market-core-1.0-SNAPSHOT.jar`:

```bash
./build.sh
```

Or with Maven / Make directly:

```bash
mvn clean package
make build
```

Note: on macOS with Homebrew OpenJDK, `build.sh` and `run.sh` fall back to `/opt/homebrew/opt/openjdk` if `JAVA_HOME` is not set.

## Run

Interactive terminal mode prints `# ` before each command:

```bash
./run.sh
# or
make run
```

Example session:

```text
# REGISTER user1
Success
# CREATE_LISTING user1 'Phone model 8' 'Black color, brand new' 1000 'Electronics'
100001
# GET_TOP_CATEGORY user1
Electronics
```

Press `Ctrl+D` (`EOF`) to quit.

When `STDIN` is piped or redirected, `# ` is suppressed automatically so `STDOUT` matches raw expected output:

```bash
./run.sh <<'EOF'
REGISTER user1
CREATE_LISTING user1 'Phone model 8' 'Black color, brand new' 1000 'Electronics'
GET_LISTING user1 100001
CREATE_LISTING user1 'Black shoes' 'Training shoes' 100 'Sports'
REGISTER user2
REGISTER user2
CREATE_LISTING user2 'T-shirt' 'White color' 20 'Sports'
GET_LISTING user1 100003
GET_CATEGORY user1 'Fashion' sort_time asc
GET_CATEGORY user1 'Sports' sort_time dsc
GET_CATEGORY user1 'Sports' sort_price dsc
GET_TOP_CATEGORY user1
DELETE_LISTING user1 100003
DELETE_LISTING user2 100003
GET_TOP_CATEGORY user2
DELETE_LISTING user1 100002
GET_TOP_CATEGORY user1
GET_TOP_CATEGORY user3
EOF
```

Use `--prompt` or `--no-prompt` if you want to override prompt detection explicitly.

## Tests

```bash
mvn clean test
# or
make test
```

## Implementation Notes

- **User lookup**: `InMemoryUserRepository` keys users by lowercased `Locale.ROOT` username while keeping the original casing on `User.username()`.
- **Category sorting (`GET_CATEGORY`)**: Each active category keeps two `TreeSet<Listing>` views (`byTimeAsc` and `byPriceAsc`) with `listingId` as the tie-breaker, so reads iterate pre-sorted data in `O(K)` time.
- **Top category (`GET_TOP_CATEGORY`)**: `InMemoryListingRepository` maintains a `TreeSet<CategoryRank>` ordered by `(count DESC, latestListingId DESC, category DESC)` and caches the current leader in `cachedTopCategory`, keeping `GET_TOP_CATEGORY` `O(1)` while writes update indexes in `O(log K + log C)`.
