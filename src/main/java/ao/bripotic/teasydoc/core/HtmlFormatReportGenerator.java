package ao.bripotic.teasydoc.core;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public final class HtmlFormatReportGenerator extends ReportGenerator {

    private static final int ROWS_PER_PAGE = 5;

    @Override
    protected String fileName() {
        return "teasydoc-pro-v1.html";
    }

    @Override
    protected void generateReportHeaderInfo() {
        String timestamp = Instant.now().toString().replace("T", " ").split("[.]")[0];

        out.printf("""
        <!doctype html>
        <html lang="pt" data-theme="light">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Teasydoc Elite | QA Pro Dashboard</title>
            <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;600;700;800&family=JetBrains+Mono:wght@400;700&display=swap" rel="stylesheet">
            <style>
                :root[data-theme="dark"] {
                    --bg: #020617; --nav-bg: rgba(2, 6, 23, 0.9);
                    --card-bg: #0f172a; --border: rgba(255, 255, 255, 0.08);
                    --text-main: #f8fafc; --text-dim: #94a3b8; --glass: rgba(255, 255, 255, 0.03);
                    --accent: #6366f1; --success: #10b981; --error: #ef4444; --warn: #f59e0b;
                }
                :root[data-theme="light"] {
                    --bg: #f8fafc; --nav-bg: rgba(248, 250, 252, 0.9);
                    --card-bg: #ffffff; --border: #e2e8f0;
                    --text-main: #0f172a; --text-dim: #64748b; --glass: #f1f5f9;
                    --accent: #4f46e5; --success: #059669; --error: #dc2626; --warn: #d97706;
                }
                
                * { box-sizing: border-box; transition: background 0.2s, color 0.2s; scroll-behavior: smooth; }
                body { margin: 0; background: var(--bg); color: var(--text-main); font-family: 'Plus Jakarta Sans', sans-serif; min-height: 100vh; overflow-x: hidden; }
                
                .navbar { padding: 0.8rem 3rem; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid var(--border); position: sticky; top: 0; background: var(--nav-bg); backdrop-filter: blur(12px); z-index: 1000; flex-wrap: wrap; gap: 1rem; }
                
                .search-container { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; }
                .filter-btns { display: flex; gap: 4px; background: var(--glass); padding: 4px; border-radius: 12px; border: 1px solid var(--border); }
                .f-btn { background: transparent; border: none; color: var(--text-dim); padding: 6px 14px; border-radius: 8px; cursor: pointer; font-size: 10px; font-weight: 800; text-transform: uppercase; }
                .f-btn.active { background: var(--accent); color: white; box-shadow: 0 4px 10px rgba(99, 102, 241, 0.3); }

                .theme-toggle { background: var(--glass); border: 1px solid var(--border); color: var(--text-main); padding: 8px 16px; border-radius: 10px; cursor: pointer; font-size: 0.7rem; font-weight: 700; display: flex; align-items: center; gap: 8px; }

                .dashboard-header { display: flex; gap: 1.5rem; padding: 2rem 3rem 0; align-items: stretch; flex-wrap: wrap; }
                .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 1rem; flex: 2; }
                .stat-pill { background: var(--card-bg); border: 1px solid var(--border); padding: 1.2rem; border-radius: 20px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); position: relative; overflow: hidden; }
                .stat-pill::after { content: ''; position: absolute; left: 0; top: 0; height: 100%%; width: 4px; background: var(--accent); }
                .stat-label { font-size: 0.6rem; text-transform: uppercase; color: var(--text-dim); font-weight: 800; letter-spacing: 1px; }
                .stat-val { font-size: 1.5rem; font-weight: 800; margin-top: 5px; white-space: nowrap; }
                .stat-perc { font-size: 0.75rem; font-weight: 700; opacity: 0.7; margin-left: 6px; }

                .chart-container { background: var(--card-bg); border: 1px solid var(--border); padding: 1rem 2.5rem; border-radius: 24px; display: flex; align-items: center; gap: 20px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); flex: 1; min-width: 280px; }
                .donut-chart { width: 75px; height: 75px; transform: rotate(-90deg); }

                .health-banner { margin: 1.5rem 3rem 0; padding: 12px 20px; border-radius: 16px; display: flex; align-items: center; gap: 15px; font-size: 0.75rem; font-weight: 800; border: 1px solid var(--border); background: var(--card-bg); flex-wrap: wrap; }
                .quick-nav { display: flex; gap: 6px; margin-left: auto; flex-wrap: wrap; }
                .quick-nav a { color: white; text-decoration: none; background: var(--error); padding: 4px 10px; border-radius: 6px; font-size: 9px; font-family: 'JetBrains Mono'; }

                .main-scroll { display: grid; grid-template-columns: repeat(4, 1fr); gap: 1.5rem; padding: 2rem 3rem; align-items: flex-start; }
                .column { display: flex; flex-direction: column; min-width: 0; width: 100%%; }
                .req-name { font-weight: 800; font-size: 1.1rem; margin-bottom: 12px; color: var(--accent); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                
                /* MELHORIA: Resumo do Requirement maior e mais legível */
                .req-summary { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; background: var(--glass); padding: 12px 8px; border-radius: 14px; border: 1px solid var(--border); }
                .req-summary div { display: flex; flex-direction: column; align-items: center; gap: 3px; border-right: 1px solid var(--border); }
                .req-summary div:last-child { border-right: none; }
                .req-summary b { font-size: 11px; font-weight: 800; }
                .req-summary .perc { font-size: 9px; font-weight: 700; opacity: 0.8; }

                .ticket { background: var(--card-bg); border: 1px solid var(--border); border-radius: 20px; padding: 1.2rem; margin-top: 1rem; box-shadow: 0 4px 12px rgba(0,0,0,0.03); display: flex; flex-direction: column; gap: 10px; }
                .card-header { display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-wrap: wrap; }
                .ct-badge { font-family: 'JetBrains Mono'; background: var(--accent); color: #fff; padding: 3px 8px; border-radius: 6px; font-size: 9px; font-weight: 700; }
                .tag-status { font-size: 9px; font-weight: 800; padding: 3px 10px; border-radius: 12px; text-transform: uppercase; }
                .tag-PASSED { background: rgba(16, 185, 129, 0.1); color: var(--success); }
                .tag-FAILED { background: rgba(239, 68, 68, 0.1); color: var(--error); }
                .tag-ABORTED { background: rgba(245, 158, 11, 0.1); color: var(--warn); }
                
                .scenario-name { font-weight: 700; font-size: 0.9rem; line-height: 1.4; color: var(--text-main); }
                .description { font-size: 0.8rem; color: var(--text-dim); line-height: 1.5; word-break: break-word; }
                
                .card-footer { display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-wrap: wrap; margin-top: 5px; }
                .rule-tag { font-family: 'JetBrains Mono'; font-size: 10px; color: var(--accent); background: rgba(99, 102, 241, 0.08); padding: 4px 8px; border-radius: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 70%%; }

                .evidence-btn { width: 100%%; padding: 8px; background: var(--glass); border: 1px dashed var(--border); border-radius: 8px; color: var(--text-main); font-size: 9px; font-weight: 800; cursor: pointer; }
                .error-trace { background: #0f172a; color: #fca5a5; border-radius: 10px; padding: 12px; font-family: 'JetBrains Mono'; font-size: 9px; border: 1px solid rgba(239, 68, 68, 0.2); overflow-x: auto; }

                .pagination-ctrl { display: flex; justify-content: space-between; align-items: center; padding-top: 10px; gap: 5px; }
                .p-btn { background: var(--glass); border: 1px solid var(--border); color: var(--text-main); padding: 6px 10px; border-radius: 8px; cursor: pointer; font-size: 0.65rem; font-weight: 800; flex: 1; }
                .p-btn:disabled { opacity: 0.3; }

                @media (max-width: 1600px) { .main-scroll { grid-template-columns: repeat(3, 1fr); } }
                @media (max-width: 1200px) { .main-scroll { grid-template-columns: repeat(2, 1fr); } }
                @media (max-width: 768px) { .main-scroll { grid-template-columns: 1fr; padding: 1rem; } .dashboard-header { padding: 1rem; } .navbar { padding: 1rem; } }
            </style>
        </head>
        <body>
        <nav class="navbar">
            <div style="font-weight: 900; font-size: 1.3rem;">TEASY<span style="color:var(--accent)">DOC</span> <span style="font-size:0.6rem; opacity:0.5; font-weight:400">PRO V1.0.2</span></div>
            <div class="search-container">
                <div class="filter-btns">
                    <button class="f-btn active" onclick="applyStatusFilter('all', this)">All</button>
                    <button class="f-btn" onclick="applyStatusFilter('passed', this)">Passed</button>
                    <button class="f-btn" onclick="applyStatusFilter('failed', this)">Failed</button>
                    <button class="f-btn" onclick="applyStatusFilter('aborted', this)">Aborted</button>
                </div>
                <input type="text" id="gSearch" placeholder="🔍 Buscar..." style="background:var(--glass); border:1px solid var(--border); color:var(--text-main); padding:8px 15px; border-radius:10px; width:160px; outline:none;" onkeyup="globalSearch()">
                <button class="theme-toggle" onclick="toggleTheme()">
                    <span id="theme-icon">☀️</span> <span id="theme-text">Light</span>
                </button>
            </div>
        </nav>
        <div id="imgModal" style="display:none; position:fixed; z-index:2000; left:0; top:0; width:100%%; height:100%%; background:rgba(0,0,0,0.9); justify-content:center; align-items:center;" onclick="this.style.display='none'"><img id="modalImg" style="max-width:90%%; max-height:90%%; border-radius:8px;"></div>
        """, timestamp);
    }

    @Override
    protected void generateResume(ResumeType type, Collection<TestResult> results) {
        statistic = new TestsResultStatistic(results);
        if (type == ResumeType.EXECUTIVE) {
            long totalMillis = results.stream().mapToLong(TestResult::duration).sum();
            long minutes = TimeUnit.MILLISECONDS.toMinutes(totalMillis);
            long seconds = TimeUnit.MILLISECONDS.toSeconds(totalMillis) % 60;
            String durationFormatted = String.format("%02dm %02ds", minutes, seconds);

            double total = Math.max(1, statistic.total());
            double percFailed = (statistic.failed() / total) * 100;
            double percAborted = (statistic.aborted() / total) * 100;

            double stroke = 219.9;
            double offset = stroke - (statistic.successRate() / 100.0) * stroke;

            out.printf("""
            <div class="dashboard-header">
                <div class="stats-grid">
                    <div class="stat-pill"><div class="stat-label">Execuções</div><div class="stat-val">%d</div></div>
                    <div class="stat-pill" style="--accent:var(--success)"><div class="stat-label">Passed</div><div class="stat-val" style="color:var(--success)">%d <span class="stat-perc">%.1f%%</span></div></div>
                    <div class="stat-pill" style="--accent:var(--error)"><div class="stat-label">Failed</div><div class="stat-val" style="color:var(--error)">%d <span class="stat-perc">%.1f%%</span></div></div>
                    <div class="stat-pill" style="--accent:var(--warn)"><div class="stat-label">Aborted</div><div class="stat-val" style="color:var(--warn)">%d <span class="stat-perc">%.1f%%</span></div></div>
                    <div class="stat-pill" style="--accent:var(--text-dim)"><div class="stat-label">Tempo Total</div><div class="stat-val">%s</div></div>
                </div>
                <div class="chart-container">
                    <svg class="donut-chart" viewBox="0 0 100 100">
                        <circle cx="50" cy="50" r="35" fill="transparent" stroke="var(--glass)" stroke-width="10"/>
                        <circle cx="50" cy="50" r="35" fill="transparent" stroke="var(--success)" stroke-width="10" 
                                stroke-dasharray="219.9" stroke-dashoffset="%.2f" stroke-linecap="round"/>
                    </svg>
                    <div>
                        <div class="stat-val">%.1f%%</div>
                        <div class="stat-label">Efficiency</div>
                    </div>
                </div>
            </div>
            """, statistic.total(), statistic.passed(), statistic.successRate(), statistic.failed(), percFailed, statistic.aborted(), percAborted, durationFormatted, offset, statistic.successRate());

            generateHealthBanner();
        }
    }

    private void generateHealthBanner() {
        List<TestResult> failedTests = mapOfTestResultList.getFailedTestResultList();
        boolean healthy = failedTests.isEmpty();
        out.printf("""
            <div class="health-banner">
                <div style="width:10px; height:10px; border-radius:50%%; background:%s; box-shadow: 0 0 10px %s"></div>
                <span style="color:%s; letter-spacing: 0.5px;">%s</span>
                <div class="quick-nav">
            """,
                healthy ? "var(--success)" : "var(--error)",
                healthy ? "var(--success)" : "var(--error)",
                healthy ? "var(--success)" : "var(--error)",
                healthy ? "SYSTEM HEALTHY" : "CRITICAL FAILURES");

        if (!healthy) {
            for (TestResult r : failedTests) {
                String id = toAnchor(r.requirementCode() + "-" + r.scenarioCode() + "-" + r.caseCode() + "-" + r.duration());
                out.printf("<a href=\"#%s\">CT-%s</a>", id, r.caseCode());
            }
        }
        out.println("</div></div><div class=\"main-scroll\">");
    }

    @Override
    protected void generateTable(Map.Entry<String, List<TestResult>> entry) {
        String reqId = toAnchor(entry.getKey());
        TestsResultStatistic s = new TestsResultStatistic(entry.getValue());

        double total = Math.max(1, s.total());
        double pPassed = (s.passed() / total) * 100;
        double pFailed = (s.failed() / total) * 100;
        double pAborted = (s.aborted() / total) * 100;

        out.printf("""
            <div class="column" id="col-%s">
                <div class="req-name" title="%s">%s</div>
                <div class="req-summary">
                    <div><b style="color:var(--success)">%d</b><span class="perc" style="color:var(--success)">%.0f%%</span></div>
                    <div><b style="color:var(--error)">%d</b><span class="perc" style="color:var(--error)">%.0f%%</span></div>
                    <div><b style="color:var(--warn)">%d</b><span class="perc" style="color:var(--warn)">%.0f%%</span></div>
                    <div><b style="color:var(--text-dim)">%d</b><span class="perc" style="color:var(--text-dim)">Tot</span></div>
                </div>
                <div class="card-stack" id="stack-%s">
        """, reqId, entry.getKey(), entry.getKey(), s.passed(), pPassed, s.failed(), pFailed, s.aborted(), pAborted, s.total(), reqId);

        for (TestResult r : entry.getValue()) fillTableLine(r);

        out.printf("""
                </div>
                <div class="pagination-ctrl">
                    <button class="p-btn" id="prev-%s" onclick="pager('%s', -1)">←</button>
                    <button class="p-btn" id="next-%s" onclick="pager('%s', 1)">→</button>
                </div>
                <div id="page-info-%s" style="text-align:center; font-size:9px; font-weight:800; color:var(--text-dim); margin-top:4px"></div>
            </div>
            <script>initCol('%s', %d);</script>
        """, reqId, reqId, reqId, reqId, reqId, reqId, ROWS_PER_PAGE);
    }

    @Override
    protected void fillTableLine(TestResult r) {
        String id = toAnchor(r.requirementCode() + "-" + r.scenarioCode() + "-" + r.caseCode() + "-" + r.duration());
        String evidenceHtml = (r.status().equals("FAILED")) ?
                "<button class='evidence-btn' onclick='openImg(\"https://via.placeholder.com/1200x800/ef4444/ffffff?text=Evidence+Screenshot\")'>🖼️ VIEW EVIDENCE</button>" : "";

        out.printf("""
            <div class="ticket %s" id="%s" data-status="%s" data-search="%s %s %s">
                <div class="card-header">
                    <span class="ct-badge">CT-%s</span><span class="tag-status tag-%s">%s</span>
                </div>
                <div class="scenario-name">%s</div>
                <div class="description">%s</div>
                <div class="card-footer">
                    <span class="rule-tag" title="Rule: %s">Rule: %s</span>
                    <span style="font-size:9px; font-weight:800; opacity:0.5">%dms</span>
                </div>
                %s
                %s
            </div>
            """, r.status().toLowerCase(), id, r.status().toLowerCase(),
                r.scenarioCode().toLowerCase(), r.description().toLowerCase(), r.caseCode().toLowerCase(),
                r.caseCode(), r.status(), r.status(), r.scenarioCode(), r.description(), r.ruleCode(), r.ruleCode(), r.duration(),
                evidenceHtml,
                r.status().equals("FAILED") ? "<div class='error-trace'>" + sanitize(r.error()) + "</div>" : "");
    }

    @Override
    protected void generateSummary() {
        out.print("""
        </div>
        <script>
            let currentStatusFilter = 'all';

            function toggleTheme() {
                const html = document.documentElement;
                const isDark = html.getAttribute('data-theme') === 'dark';
                const newTheme = isDark ? 'light' : 'dark';
                html.setAttribute('data-theme', newTheme);
                document.getElementById('theme-icon').innerText = isDark ? '🌙' : '☀️';
                document.getElementById('theme-text').innerText = isDark ? 'Dark' : 'Light';
            }

            function openImg(src) {
                document.getElementById('modalImg').src = src;
                document.getElementById('imgModal').style.display = 'flex';
            }

            window.columns = {};
            function initCol(id, size) { window.columns[id] = { current: 1, size: size }; renderCol(id); }

            function renderCol(id) {
                const conf = window.columns[id];
                const stack = document.getElementById('stack-'+id);
                const q = document.getElementById('gSearch').value.toLowerCase();
                
                const cards = Array.from(stack.querySelectorAll('.ticket')).filter(t => {
                    const matchesSearch = t.getAttribute('data-search').includes(q);
                    const matchesStatus = currentStatusFilter === 'all' || t.getAttribute('data-status') === currentStatusFilter;
                    return matchesSearch && matchesStatus;
                });

                const total = Math.ceil(cards.length / conf.size) || 1;
                if(conf.current > total) conf.current = total;
                if(conf.current < 1) conf.current = 1;

                stack.querySelectorAll('.ticket').forEach(t => t.style.display = 'none');
                cards.forEach((c, i) => {
                    if (i >= (conf.current-1)*conf.size && i < conf.current*conf.size) c.style.display = 'flex';
                });

                document.getElementById('page-info-'+id).innerText = conf.current + ' / ' + total;
                document.getElementById('prev-'+id).disabled = conf.current <= 1;
                document.getElementById('next-'+id).disabled = conf.current >= total;
            }

            function pager(id, dir) { window.columns[id].current += dir; renderCol(id); }

            function globalSearch() {
                Object.keys(window.columns).forEach(id => { window.columns[id].current = 1; renderCol(id); });
            }

            function applyStatusFilter(status, btn) {
                currentStatusFilter = status;
                document.querySelectorAll('.f-btn').forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                globalSearch();
            }
        </script>
        </body>
        </html>
        """);
    }

    @Override protected void generateFailureSummary() {}
    @Override protected void generateTableHeader() {}
    private String sanitize(String v) { return (v == null || v.isBlank() || v.equals("-")) ? "N/A" : v.replace("<", "&lt;").replace(">", "&gt;"); }
}