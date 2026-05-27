import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Sidebar from "../components/layout/Sidebar";
import MenuOverlay from "../components/layout/MenuOverlay";
import SearchCriteria from "../components/investors/SearchCriteria";
import SearchResults from "../components/investors/SearchResults";
import AddNewInvestorModal from "../components/investors/AddNewInvestorModal";
import EmptySearchConfirm from "../components/investors/EmptySearchConfirm";
import { searchInvestors } from "../services/investorService";
import type { Investor, InvestorSearchParams } from "../types/investor";
import styles from "../components/investors/Investors.module.css";

const DEFAULT_PARAMS: InvestorSearchParams = {
  investorId: "",
  investorName: "",
  investorStatus: "All",
  investorAccountId: "",
  dobFrom: "",
  dobTo: "",
  hasActiveAccountOnly: false,
  email: "",
  postcode: "",
};

function isEmptySearch(params: InvestorSearchParams): boolean {
  return (
    !params.investorId &&
    !params.investorName &&
    (!params.investorStatus || params.investorStatus === "All") &&
    !params.investorAccountId &&
    !params.dobFrom &&
    !params.dobTo &&
    !params.hasActiveAccountOnly &&
    !params.email &&
    !params.postcode
  );
}

export default function InvestorsPage() {
  const [menuOpen, setMenuOpen] = useState(false);
  const [criteriaCollapsed, setCriteriaCollapsed] = useState(false);
  const [params, setParams] = useState<InvestorSearchParams>(DEFAULT_PARAMS);
  const [showConfirm, setShowConfirm] = useState(false);
  const [showAddNew, setShowAddNew] = useState(false);

  const [resultState, setResultState] = useState<"idle" | "loading" | "done" | "empty">("idle");
  const [investors, setInvestors] = useState<Investor[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [lastSearchParams, setLastSearchParams] = useState<InvestorSearchParams>(DEFAULT_PARAMS);

  const navigate = useNavigate();

  const executeSearch = async (searchParams: InvestorSearchParams, pg = 1, ps = pageSize) => {
    setResultState("loading");
    setLastSearchParams(searchParams);
    try {
      const res = await searchInvestors(searchParams, pg, ps);
      setInvestors(res.content);
      setTotalElements(res.totalElements);
      setTotalPages(res.totalPages);
      setPage(pg);
      setResultState(res.content.length === 0 ? "empty" : "done");
    } catch {
      setResultState("empty");
    }
  };

  const handleRetrieve = () => {
    if (isEmptySearch(params)) {
      setShowConfirm(true);
    } else {
      executeSearch(params, 1, pageSize);
    }
  };

  const handleConfirmContinue = () => {
    setShowConfirm(false);
    executeSearch(params, 1, pageSize);
  };

  const handleClear = () => {
    setParams(DEFAULT_PARAMS);
    setResultState("idle");
    setInvestors([]);
    setTotalElements(0);
    setTotalPages(1);
    setPage(1);
  };

  const handlePageChange = (pg: number) => {
    executeSearch(lastSearchParams, pg, pageSize);
  };

  const handlePageSizeChange = (ps: number) => {
    setPageSize(ps);
    executeSearch(lastSearchParams, 1, ps);
  };

  return (
    <div style={{ display: "flex", height: "100vh", overflow: "hidden" }}>
      <Sidebar onOpenMenu={() => setMenuOpen(true)} />

      <div className={styles.page}>
        {/* Header */}
        <div className={styles.header}>
          <div className={styles.breadcrumb}>
            <a onClick={() => navigate("/dashboard")} style={{ cursor: "pointer" }}>Home</a>
            {" / "}
            <span>Investors</span>
          </div>
          <div className={styles.headerRow}>
            <h1 className={styles.pageTitle}>Investors</h1>
            <button className={styles.btnAddNew} onClick={() => setShowAddNew(true)}>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
                <line x1="12" y1="5" x2="12" y2="19" />
                <line x1="5" y1="12" x2="19" y2="12" />
              </svg>
              Add New
            </button>
          </div>
        </div>

        {/* Content */}
        <div className={styles.content}>
          <SearchCriteria
            params={params}
            onChange={setParams}
            onRetrieve={handleRetrieve}
            onClear={handleClear}
            collapsed={criteriaCollapsed}
            onToggle={() => setCriteriaCollapsed((v) => !v)}
          />

          <SearchResults
            onRowClick={(investorId) => navigate(`/investors/${investorId}`)}
            investors={investors}
            totalElements={totalElements}
            totalPages={totalPages}
            page={page}
            pageSize={pageSize}
            state={resultState}
            searchParams={lastSearchParams}
            onPageChange={handlePageChange}
            onPageSizeChange={handlePageSizeChange}
          />
        </div>
      </div>

      {/* Loading overlay */}
      {resultState === "loading" && (
        <div className={styles.loadingOverlay}>
          <span className={styles.spinner} />
        </div>
      )}

      {/* Confirm empty search */}
      {showConfirm && (
        <EmptySearchConfirm
          onCancel={() => setShowConfirm(false)}
          onContinue={handleConfirmContinue}
        />
      )}

      {/* Add New modal */}
      {showAddNew && (
        <AddNewInvestorModal onClose={() => setShowAddNew(false)} />
      )}

      <MenuOverlay visible={menuOpen} onClose={() => setMenuOpen(false)} />
    </div>
  );
}