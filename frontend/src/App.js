
import React, { useEffect, useState } from "react";
import {
  Search,
  Building2,
  MapPin,
  CalendarDays,
  IndianRupee,
  ChevronLeft,
  ChevronRight,
  AlertCircle,
  RotateCcw,
  FileSearch,
  Info,
  ArrowRight
} from "lucide-react";

import {
  searchCompanies,
  getFilterOptions
} from "./api/companyApi";

import "./App.css";

function App() {
  const [query, setQuery] = useState("");
  const [stateFilter, setStateFilter] = useState("");
  const [statusFilter, setStatusFilter] = useState("");

  const [states, setStates] = useState([]);
  const [statuses, setStatuses] = useState([]);

  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const pageSize = 10;

  useEffect(() => {
    const loadFilterOptions = async () => {
      try {
        const data = await getFilterOptions();
        setStates(data.states || []);
        setStatuses(data.statuses || []);
      } catch (err) {
        console.error("Filter options error:", err);
      }
    };

    loadFilterOptions();
  }, []);

  useEffect(() => {
    loadCompanies(0);
    // Initial request only.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const loadCompanies = async (pageNumber = 0, filters = null) => {
    try {
      setLoading(true);
      setError("");

      const activeFilters = filters || {
        q: query,
        state: stateFilter,
        status: statusFilter
      };

      const data = await searchCompanies({
        q: activeFilters.q,
        state: activeFilters.state,
        status: activeFilters.status,
        page: pageNumber,
        size: pageSize
      });

      setCompanies(data.content || []);
      setPage(data.number ?? pageNumber);
      setTotalPages(data.totalPages ?? 0);
      setTotalElements(data.totalElements ?? 0);
    } catch (err) {
      console.error("Company search error:", err);

      setError(
          err.response?.data?.message ||
          "Unable to connect to the server. Please check that the backend is running."
      );

      setCompanies([]);
      setPage(0);
      setTotalPages(0);
      setTotalElements(0);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (event) => {
    event.preventDefault();

    if (query.length > 150) {
      setError("Search query must be 150 characters or fewer.");
      return;
    }

    loadCompanies(0);
  };

  const handleClear = () => {
    const emptyFilters = {
      q: "",
      state: "",
      status: ""
    };

    setQuery("");
    setStateFilter("");
    setStatusFilter("");

    loadCompanies(0, emptyFilters);
  };

  const handleFilterChange = (type, value) => {
    if (type === "state") {
      setStateFilter(value);
    } else {
      setStatusFilter(value);
    }
  };

  const formatCurrency = (amount) => {
    if (amount == null) {
      return "Not available";
    }

    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 0
    }).format(amount);
  };

  const formatDate = (date) => {
    if (!date) return "Not available";

    const parsedDate = new Date(`${date}T00:00:00`);

    if (Number.isNaN(parsedDate.getTime())) {
      return date;
    }

    return parsedDate.toLocaleDateString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric"
    });
  };

  const getMatchLabel = (matchType) => {
    const labels = {
      COMPANY_NUMBER: "Company number match",
      CURRENT_NAME: "Exact name match",
      FORMER_NAME: "Former name match",
      FUZZY_NAME: "Fuzzy match",
      PARTIAL_NAME: "Partial name match",
      PARTIAL_FORMER_NAME: "Former name match"
    };

    return labels[matchType] || matchType || null;
  };

  const getMatchClass = (matchType) => {
    if (matchType === "COMPANY_NUMBER") return "match-number";
    if (matchType === "CURRENT_NAME") return "match-exact";
    if (matchType === "FORMER_NAME") return "match-former";
    if (matchType === "FUZZY_NAME") return "match-fuzzy";
    if (matchType?.includes("FORMER_NAME")) return "match-former";

    return "match-partial";
  };

  const getStatusClass = (status) => {
    return status?.toLowerCase().replace(/\s+/g, "-") || "";
  };

  const hasActiveFilters =
      query.trim() !== "" ||
      stateFilter !== "" ||
      statusFilter !== "";

  return (
      <div className="app">

        {/* Header */}
        <header className="topbar">
          <div className="topbar-inner">
            <a href="/" className="brand" aria-label="Company Search home">
              <div className="brand-icon">
                <Building2 size={23} />
              </div>

              <span>
              Company<span className="brand-highlight">Search</span>
            </span>
            </a>

            <div className="topbar-label">
              <span className="online-dot" />
              COMPANY DIRECTORY
            </div>
          </div>
        </header>

        <main className="main-content">

          {/* Hero */}
          <section className="hero">
            <div className="eyebrow">
              <span className="eyebrow-line" />
              COMPANY INTELLIGENCE
            </div>

            <h1>
              Find the <span>right company.</span>
            </h1>

            <p>
              Search Indian companies by registered name, former name or
              registration number. Even if you don't know the exact spelling.
            </p>

            <div className="hero-features">
            <span>
              <Search size={15} />
              Smart search
            </span>
              <span>
              <FileSearch size={15} />
              Former name lookup
            </span>
              <span>
              <Building2 size={15} />
              Company details
            </span>
            </div>
          </section>

          {/* Search panel */}
          <section className="search-panel">
            <form onSubmit={handleSearch}>

              <label htmlFor="company-search">
                Search companies
              </label>

              <div className="search-input-wrapper">
                <Search size={20} className="search-icon" />

                <input
                    id="company-search"
                    type="search"
                    placeholder="Company name, former name, or registration number..."
                    value={query}
                    maxLength={150}
                    onChange={(event) => setQuery(event.target.value)}
                    aria-label="Search companies"
                />

                <button type="submit" disabled={loading}>
                  <Search size={17} />
                  <span>Search</span>
                </button>
              </div>

              <div className="search-hint">
                Search by company name, CIN or previous registered name.
              </div>

              <div className="filters">

                <div className="filter-field">
                  <label htmlFor="state-filter">State</label>

                  <select
                      id="state-filter"
                      value={stateFilter}
                      onChange={(event) =>
                          handleFilterChange("state", event.target.value)
                      }
                  >
                    <option value="">All states</option>

                    {states.map((state) => (
                        <option key={state} value={state}>
                          {state}
                        </option>
                    ))}
                  </select>
                </div>

                <div className="filter-field">
                  <label htmlFor="status-filter">Company status</label>

                  <select
                      id="status-filter"
                      value={statusFilter}
                      onChange={(event) =>
                          handleFilterChange("status", event.target.value)
                      }
                  >
                    <option value="">All statuses</option>

                    {statuses.map((status) => (
                        <option key={status} value={status}>
                          {status}
                        </option>
                    ))}
                  </select>
                </div>

                <button
                    type="button"
                    className="clear-button"
                    onClick={handleClear}
                    disabled={loading || !hasActiveFilters}
                >
                  <RotateCcw size={15} />
                  Clear all
                </button>

              </div>
            </form>
          </section>

          {/* Results */}
          <section className="results-section">

            <div className="results-heading">
              <div>
                <div className="section-eyebrow">DIRECTORY RESULTS</div>
                <h2>Search results</h2>

                <p aria-live="polite">
                  {loading
                      ? "Searching companies..."
                      : `${totalElements.toLocaleString("en-IN")} companies found`}
                </p>
              </div>

              <div className="result-count">
                {companies.length} shown
              </div>
            </div>

            {/* Loading */}
            {loading && (
                <div className="message loading-message">
                  <div className="loader" />
                  <p>Searching company records...</p>
                </div>
            )}

            {/* Error */}
            {!loading && error && (
                <div className="message error-message" role="alert">
                  <AlertCircle size={25} />
                  <div>
                    <h3>Something went wrong</h3>
                    <p>{error}</p>
                    <button
                        type="button"
                        className="text-action"
                        onClick={() => loadCompanies(page)}
                    >
                      Try again <ArrowRight size={15} />
                    </button>
                  </div>
                </div>
            )}

            {/* No results */}
            {!loading && !error && companies.length === 0 && (
                <div className="message empty-message">
                  <div className="empty-icon">
                    <FileSearch size={32} />
                  </div>

                  <h3>No companies found</h3>

                  <p>
                    We couldn't find a company matching your search.
                    Try a different spelling, a shorter company name,
                    or search using the registration number.
                  </p>

                  <div className="suggestion-list">
                    <span>Things to try</span>
                    <ul>
                      <li>Check the spelling of the company name.</li>
                      <li>Try searching with fewer words.</li>
                      <li>Remove filters to broaden your results.</li>
                    </ul>
                  </div>

                  <button
                      type="button"
                      className="secondary-button"
                      onClick={handleClear}
                  >
                    <RotateCcw size={15} />
                    Clear search and filters
                  </button>
                </div>
            )}

            {/* Company cards */}
            {!loading && !error && companies.length > 0 && (
                <div className="company-list">

                  {companies.map((company) => (
                      <article
                          className="company-card"
                          key={company.id}
                      >

                        <div className="company-main">

                          <div className="company-icon">
                            <Building2 size={21} />
                          </div>

                          <div className="company-info">
                            <h3>{company.name}</h3>

                            <p className="company-number">
                              CIN: {company.companyNumber}
                            </p>
                          </div>

                          <span
                              className={`status-badge ${getStatusClass(company.status)}`}
                          >
                      <span className="status-dot" />
                            {company.status || "Unknown status"}
                    </span>

                        </div>

                        <div className="company-details">

                          <div className="detail-item">
                            <MapPin size={16} />
                            <div>
                              <span className="detail-label">Registered state</span>
                              <span className="detail-value">
                          {company.state || "Unknown state"}
                        </span>
                            </div>
                          </div>

                          <div className="detail-item">
                            <CalendarDays size={16} />
                            <div>
                              <span className="detail-label">Incorporated</span>
                              <span className="detail-value">
                          {formatDate(company.incorporated)}
                        </span>
                            </div>
                          </div>

                          <div className="detail-item">
                            <IndianRupee size={16} />
                            <div>
                              <span className="detail-label">Paid-up capital</span>
                              <span className="detail-value">
                          {formatCurrency(company.paidUpCapitalInr)}
                        </span>
                            </div>
                          </div>

                        </div>

                        {/* Match information */}
                        {company.matchType && (
                            <div className="match-information">

                              <div className="match-heading">
                                <Info size={15} />
                                <span>Search relevance</span>
                              </div>

                              <span
                                  className={`match-badge ${getMatchClass(company.matchType)}`}
                              >
                        {getMatchLabel(company.matchType)}
                      </span>

                              {company.matchExplanation && (
                                  <p className="match-explanation">
                                    {company.matchExplanation}
                                  </p>
                              )}

                            </div>
                        )}

                        {/* Former names */}
                        {company.oldNames?.length > 0 && (
                            <div className="old-names">
                      <span className="old-names-label">
                        Former registered names
                      </span>

                              <span className="old-names-value">
                        {company.oldNames.join(", ")}
                      </span>
                            </div>
                        )}

                      </article>
                  ))}

                </div>
            )}

            {/* Pagination */}
            {!loading && !error && totalPages > 0 && (
                <div className="pagination">

                  <button
                      type="button"
                      onClick={() => loadCompanies(page - 1)}
                      disabled={page === 0 || loading}
                  >
                    <ChevronLeft size={17} />
                    Previous
                  </button>

                  <span>
                Page <strong>{page + 1}</strong> of {totalPages}
              </span>

                  <button
                      type="button"
                      onClick={() => loadCompanies(page + 1)}
                      disabled={page >= totalPages - 1 || loading}
                  >
                    Next
                    <ChevronRight size={17} />
                  </button>

                </div>
            )}

          </section>
        </main>

        <footer className="footer">
          <div>
            <Building2 size={17} />
            <span>
            Company<span className="brand-highlight">Search</span>
          </span>
          </div>

          <p>Company information directory</p>
        </footer>

      </div>
  );
}

export default App;
