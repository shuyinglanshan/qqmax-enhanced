package com.tencent.qqlitepro.qqmax;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;

/**
 * Idempotence guard for the settings home page's title card
 * (fbtype round).
 *
 * The bug (lan's screenshots, 2026-12-04 23:31 and 23:56): the
 * home page's title card - the author's menuHeader() bar,
 * "模块设置" title + notice bell - shows up N times,
 * stacked, each copy narrower than the one above, and the
 * count grows by one on every return / re-entry to the home
 * page. The exit bar below stays single since the crashpick
 * round.
 *
 * Why the crashpick fix missed it: pruneStaleShell() walks the
 * live group's ancestors and prunes sibling subtrees that
 * CONTAIN a BackNav bar (BAR_TAG). The stale title card is a
 * direct child of the stale page group, a SIBLING of the bar -
 * its own subtree contains no bar, so the prune never matched
 * it. The bars (and the row cards hanging next to them) got
 * pruned; the headers survived, one per stale nesting level.
 * The stepwise narrowing is the fingerprint of the geometry:
 * every stale level contributes the skinned page's side
 * padding once more around the live page.
 *
 * Why the header can stack at all: menuHeader() is built by
 * the author's SettingsInjector.renderMenu (classes9) and
 * added exactly once into the group it is handed, after that
 * group is cleared - inside one group stacking is impossible.
 * The group identity comes from the host settings fragment
 * (getGroup()) / the shell's sPageGroup, and on lan's device
 * a re-render lands in a group nested inside the previous
 * page tree, leaving the previous header outside the cleared
 * container. We do not control the host side of that, so the
 * guarantee is enforced on our side, at the one point that
 * runs after every home render (HomeRows' renderMenu hook):
 *
 *  1. The title card carries a DEDICATED VIEW ID from birth
 *     (SettingsInjector.menuHeader stamps HEADER_ID on the
 *     bar it builds; classes9 patch of this round). An id,
 *     not a tag: the header's tag slot is the author's own
 *     (his rows use it for mode integers), and the previous
 *     rounds showed every tag-based guard on this page
 *     eventually losing its marker.
 *  2. sweep() runs after every home render and enforces, over
 *     the live page's whole window tree: exactly one stamped
 *     header (the live group's own; a fallback keeps the
 *     first in tree order if the live group has none) and
 *     exactly one BackNav top bar (the live group's first).
 *  3. Stale shell groups on the live group's ancestor chain
 *     (recognisable by the SHELL_TAG BackNav.arm left on
 *     them) get their padding zeroed once the sweep has
 *     removed their stale children, so the empty leftover
 *     shells stop indenting the live page - the visual half
 *     of the bug.
 *
 * This class deliberately uses only View / ViewGroup APIs so
 * its logic can be exercised off-device against stub views
 * (see the fbtype round's harness): the same production
 * source is compiled into the module and into the harness.
 */
public final class HeaderGuard {
    private HeaderGuard() {}

    /** Dedicated id stamped on the home title card at build
     *  time. "QHK1" - far outside any aapt-generated range the
     *  host or the module uses, so find-by-id over the page
     *  tree can only ever match the title card. */
    public static final int HEADER_ID = 0x51484B31;

    public static boolean isHeader(View v) {
        return v != null && v.getId() == HEADER_ID;
    }

    private static boolean isBar(View v) {
        // BackNav.BAR_TAG is a compile-time constant: inlined
        // here, no runtime dependency on BackNav.
        return v != null && BackNav.BAR_TAG.equals(v.getTag());
    }

    private static boolean isShellRoot(View v) {
        // BackNav.SHELL_TAG: same inlining note as BAR_TAG.
        return v != null && BackNav.SHELL_TAG.equals(v.getTag());
    }

    // ------------------------------------------------------------ counting

    public static int countHeaders(View root) {
        ArrayList<View> out = new ArrayList<View>();
        collect(root, true, out);
        return out.size();
    }

    public static int countBars(View root) {
        ArrayList<View> out = new ArrayList<View>();
        collect(root, false, out);
        return out.size();
    }

    private static void collect(View v, boolean headers,
                                ArrayList<View> out) {
        if (v == null) return;
        if (headers ? isHeader(v) : isBar(v)) {
            out.add(v);
            return; // a matched subtree is never nested in another
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collect(vg.getChildAt(i), headers, out);
            }
        }
    }

    private static View firstIn(View root, boolean headers) {
        ArrayList<View> out = new ArrayList<View>();
        collect(root, headers, out);
        return out.isEmpty() ? null : out.get(0);
    }

    // ------------------------------------------------------------ sweep

    /**
     * Enforces the one-header / one-bar invariant over the
     * window tree the live home page group belongs to.
     * Returns {headersRemoved, barsRemoved, shellsFlattened}.
     * Fully defensive: any failure leaves the page untouched.
     */
    public static int[] sweep(ViewGroup live) {
        int[] res = {0, 0, 0};
        try {
            if (live == null) return res;
            // Top of this window's view tree.
            View root = live;
            ViewParent p = live.getParent();
            int hops = 0;
            while (p instanceof View && hops++ < 24) {
                root = (View) p;
                p = root.getParent();
            }
            // --- headers: keep the live group's own (fallback:
            // the first in tree order), remove every other one.
            ArrayList<View> headers = new ArrayList<View>();
            collect(root, true, headers);
            View keepHeader = firstIn(live, true);
            if (keepHeader == null && !headers.isEmpty()) {
                keepHeader = headers.get(0);
            }
            for (View h : headers) {
                if (h == keepHeader) continue;
                ViewParent hp = h.getParent();
                if (hp instanceof ViewGroup) {
                    ((ViewGroup) hp).removeView(h);
                    res[0]++;
                }
            }
            // --- bars: keep the live group's first, remove
            // every other bar in the tree.
            ArrayList<View> bars = new ArrayList<View>();
            collect(root, false, bars);
            View keepBar = firstIn(live, false);
            if (keepBar == null && !bars.isEmpty()) {
                keepBar = bars.get(0);
            }
            for (View b : bars) {
                if (b == keepBar) continue;
                ViewParent bp = b.getParent();
                if (bp instanceof ViewGroup) {
                    ((ViewGroup) bp).removeView(b);
                    res[1]++;
                }
            }
            // --- flatten stale shell ancestors: a group above
            // the live one that still carries the arm marker is
            // a previous render's page group; with its stale
            // children gone it is an empty shell whose skin
            // padding would keep indenting the live page.
            ViewParent pp = live.getParent();
            int up = 0;
            while (pp instanceof ViewGroup && up++ < 24) {
                ViewGroup ancestor = (ViewGroup) pp;
                if (ancestor != live && isShellRoot(ancestor)
                        && (ancestor.getPaddingLeft() != 0
                        || ancestor.getPaddingTop() != 0
                        || ancestor.getPaddingRight() != 0
                        || ancestor.getPaddingBottom() != 0)) {
                    ancestor.setPadding(0, 0, 0, 0);
                    res[2]++;
                }
                pp = ancestor.getParent();
            }
            if (res[0] > 0 || res[1] > 0 || res[2] > 0) {
                Kernel.log("[HeaderGuard] sweep: removed "
                        + res[0] + " stale header(s), " + res[1]
                        + " stale bar(s), flattened " + res[2]
                        + " shell(s); headers now "
                        + countHeaders(root) + ", bars now "
                        + countBars(root));
            }
        } catch (Throwable t) {
            Kernel.log("[HeaderGuard] sweep failed: " + t);
        }
        return res;
    }
}
