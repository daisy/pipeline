package org.daisy.dotify.formatter.impl.row;

import org.daisy.dotify.api.formatter.Context;
import org.daisy.dotify.api.formatter.FormattingTypes;
import org.daisy.dotify.api.formatter.Leader;
import org.daisy.dotify.api.formatter.Marker;
import org.daisy.dotify.api.formatter.MarkerReference;
import org.daisy.dotify.api.translator.AttributeWithContext;
import org.daisy.dotify.api.translator.BrailleTranslatorResult;
import org.daisy.dotify.api.translator.DefaultAttributeWithContext;
import org.daisy.dotify.api.translator.FollowingText;
import org.daisy.dotify.api.translator.PrecedingText;
import org.daisy.dotify.api.translator.ResolvableText;
import org.daisy.dotify.api.translator.TextWithContext;
import org.daisy.dotify.api.translator.Translatable;
import org.daisy.dotify.api.translator.TranslatableWithContext;
import org.daisy.dotify.api.translator.TranslationException;
import org.daisy.dotify.common.text.StringTools;
import org.daisy.dotify.formatter.impl.common.FormatterCoreContext;
import org.daisy.dotify.formatter.impl.search.CrossReferenceHandler;
import org.daisy.dotify.formatter.impl.search.DefaultContext;
import org.daisy.dotify.formatter.impl.segment.AnchorSegment;
import org.daisy.dotify.formatter.impl.segment.Evaluate;
import org.daisy.dotify.formatter.impl.segment.ExternalReferenceSegment;
import org.daisy.dotify.formatter.impl.segment.IdentifierSegment;
import org.daisy.dotify.formatter.impl.segment.LeaderSegment;
import org.daisy.dotify.formatter.impl.segment.MarkerReferenceSegment;
import org.daisy.dotify.formatter.impl.segment.MarkerSegment;
import org.daisy.dotify.formatter.impl.segment.PageNumberReference;
import org.daisy.dotify.formatter.impl.segment.Segment;
import org.daisy.dotify.formatter.impl.segment.Segment.SegmentType;
import org.daisy.dotify.formatter.impl.segment.Style;
import org.daisy.dotify.formatter.impl.segment.TextSegment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * TODO: Write java doc.
 *
 * @author Joel Håkansson
 */
class SegmentProcessor {

    private final List<Segment> segments;
    private final CrossReferenceHandler refs;
    private final AttributeWithContext attr;

    private DefaultContext context;
    private final boolean hasSignificantContent;
    /*
     * Whether some segments are PageNumberReference or Evaluate
     */
    private final boolean hasDynamicContent;
    private final SegmentProcessorContext processorContext;

    private int segmentIndex;
    /**
     * The active (not completed) row, as a mutable object (builder).
     *
     * Is only non-null if the previous getNext() call returned an empty result, or if the next
     * result is being created in getNext().
     */
    private RowImpl.Builder currentRow;
    /*
     * Markers, anchors and identifiers that are not associated with a particular row.
     * These are also used to temporarily store pending markers, anchors and identifiers before a
     * row has been created.
     */
    private final List<Marker> groupMarkers;
    private final List<String> groupAnchors;
    private final List<String> groupIdentifiers;
    private final List<Object> pendingExternalReferences;
    /*
     * Buffers a number of evaluated segments that follow a leader (contained in `currentLeader') in
     * a single aggregated BrailleTranslatorResult. Can only be non-null if `current' is null.
     */
    private AggregatedBrailleTranslatorResult.Builder layoutOrApplyAfterLeader;
    /*
     * If not null, this leader segment comes before `layoutOrApplyAfterLeader' or `current'.
     */
    private Leader currentLeader;
    /*
     * Contains all leaders that come after `currentLeader'
     */
    private final LeaderManager nextLeaders;
    private ListItem item;
    private int forceCount;
    /**
     * The number of unused columns to the left of the text block. Both margins and borders counts
     * as unused columns in this case. For left adjusted text, this value is typically equal to the
     * left margin.
     */
    private int unusedLeft;
    /**
     * The number of unused columns to the right of the text block. Both margins and borders counts
     * as unused columns in this case.
     */
    private int unusedRight;
    /**
     * True if at least one row has been finalized (flushed).
     */
    private boolean rowsFlushed;
    /*
     * Buffers a number of evaluated segments in a CurrentResult. Produces the actual rows that this
     * SegmentProcessor returns. Can only be non-null if `layoutOrApplyAfterLeader' is null.
     */
    private CurrentResult current;
    private boolean closed;
    private String blockId;
    private Function<PageNumberReference, String> pagenumResolver;
    private Function<Iterable<? extends MarkerReference>, String> markerRefResolver;
    private Function<Evaluate, String> expressionResolver;

    /**
     * @param available The total space available in rows for left margin, content, left and right
     *                  text indent, and reserved cells.
     */
    SegmentProcessor(
        String blockId,
        List<Segment> segments,
        int flowWidth,
        CrossReferenceHandler refs,
        DefaultContext context,
        int available,
        BlockMargin margins,
        FormatterCoreContext fcontext,
        RowDataProperties rdp
    ) {
        if (refs == null) {
            throw new IllegalArgumentException("must specify CrossReferenceHandler");
        }
        this.refs = refs;
        this.segments = Collections.unmodifiableList(removeStyles(segments).collect(Collectors.toList()));
        this.attr = buildAttributeWithContext(null, segments);
        this.context = context;
        this.groupMarkers = new ArrayList<>();
        this.groupAnchors = new ArrayList<>();
        this.groupIdentifiers = new ArrayList<>();
        this.pendingExternalReferences = new ArrayList<>();
        this.currentLeader = null;
        this.nextLeaders = new LeaderManager();
        this.hasSignificantContent = calculateSignificantContent(this.segments, context, rdp);
        this.hasDynamicContent = this.segments.stream().anyMatch(
            s -> s.getSegmentType() == SegmentType.Evaluate ||
                 s.getSegmentType() == SegmentType.PageReference);
        this.processorContext = new SegmentProcessorContext(fcontext, rdp, margins, flowWidth, available);
        this.blockId = blockId;
        this.pagenumResolver = (rs) -> {
            Integer page = refs.getPageNumber(rs.getRefId());
            if (page == null) {
                return "??";
            } else {
                return "" + rs.getNumeralStyle().format(page);
            }
        };
        this.markerRefResolver = (ref) -> {
            for (MarkerReference r : ref) {
                String marker = refs.findMarker(getContext().getCurrentPageId(), r);
                if (!"".equals(marker)) {
                    return marker;
                }
            }
            return "";
        };
        this.expressionResolver = (e) -> e.getExpression().render(getContext());
        initFields();
    }

    SegmentProcessor(SegmentProcessor template) {
        // Refs is mutable, but for now we assume that the same context should be used.
        this.refs = template.refs;
        // Context is mutable, but for now we assume that the same context should be used.
        this.context = template.context;
        this.processorContext = template.processorContext;
        this.currentRow = template.currentRow == null ? null : new RowImpl.Builder(template.currentRow);
        this.groupAnchors = new ArrayList<>(template.groupAnchors);
        this.groupMarkers = new ArrayList<>(template.groupMarkers);
        this.groupIdentifiers = new ArrayList<>(template.groupIdentifiers);
        this.pendingExternalReferences = new ArrayList<>(template.pendingExternalReferences);
        this.currentLeader = template.currentLeader;
        this.nextLeaders = new LeaderManager(template.nextLeaders);
        this.layoutOrApplyAfterLeader =
                template.layoutOrApplyAfterLeader == null ?
                null :
                new AggregatedBrailleTranslatorResult.Builder(template.layoutOrApplyAfterLeader);
        this.item = template.item;
        this.forceCount = template.forceCount;
        this.unusedLeft = template.unusedLeft;
        this.unusedRight = template.unusedRight;
        this.rowsFlushed = template.rowsFlushed;
        this.segments = template.segments;
        this.attr = template.attr;
        this.segmentIndex = template.segmentIndex;
        this.current = template.current != null ? copy(template.current) : null;
        this.closed = template.closed;
        this.hasSignificantContent = template.hasSignificantContent;
        this.hasDynamicContent = template.hasDynamicContent;
        this.blockId = template.blockId;
        this.pagenumResolver = template.pagenumResolver;
        // can't simply copy because getContext() of template would be used
        this.markerRefResolver = (ref) -> {
            for (MarkerReference r : ref) {
                String marker = refs.findMarker(getContext().getCurrentPageId(), r);
                if (!"".equals(marker)) {
                    return marker;
                }
            }
            return "";
        };
        this.expressionResolver = (e) -> e.getExpression().render(getContext());
    }

    /**
     * Filters the input list to remove styles (if present). Segments inside styles are inserted
     * at the current location in the list.
     *
     * @param segments segments containing styles
     * @return a stream of segments without styles
     */
    private static Stream<Segment> removeStyles(List<Segment> segments) {
        return segments.stream()
                .flatMap(
                    v -> v.getSegmentType() == SegmentType.Style ?
                        removeStyles(((Style) v).getSegments()) :
                        Stream.of(v)
                );
    }

    /**
     * <p>Builds a text attribute for the input segments with the specified name.
     * Style segments will be mapped into named text attributes which can
     * be passed to a marker processor or braille translator and thus be
     * used for applying the styling.</p>
     *
     * <p>In this process, the boundaries of styles will be modified in order to
     * ensure that markers adhere to the text in a line breaking
     * situation.</p>
     *
     * @param name the name of this text attribute (may be null)
     * @param in   the segments
     * @return a text attribute
     */
    private static DefaultAttributeWithContext buildAttributeWithContext(String name, List<Segment> in) {
        DefaultAttributeWithContext.Builder b;
        // Trim style scope
        int start = -1;
        int end = -1;
        boolean trimStart = false;
        boolean trimEnd = false;
        int i = 0;
        if (name != null) {
            // Scan segments for style scope
            for (Segment v : in) {
                // If significant content is encountered, set start and end of trim zone.
                if (
                    v.getSegmentType() == SegmentType.Text ||
                    v.getSegmentType() == SegmentType.Evaluate ||
                    v.getSegmentType() == SegmentType.PageReference ||
                    v.getSegmentType() == SegmentType.MarkerReference ||
                    v.getSegmentType() == SegmentType.Style
                ) {
                    if (start < 0) {
                        start = i;
                        end = i;
                    } else {
                        end = i;
                    }
                }
                i++;
            }
            trimStart = start > 0 && in.size() > 1;
            trimEnd = end < in.size() - 1 && in.size() > 1;
            if (trimStart) {
                b = new DefaultAttributeWithContext.Builder();
            } else {
                b = new DefaultAttributeWithContext.Builder(name);
            }
        } else {
            b = new DefaultAttributeWithContext.Builder();
        }
        i = 0;
        int sw = 0;
        int w = 0;
        for (Segment v : in) {
            if (trimStart && i == start) {
                DefaultAttributeWithContext.Builder c = b;
                b = new DefaultAttributeWithContext.Builder(name);
                b.add(c.build(sw));
                sw = 0;
            }
            if (v.getSegmentType() == SegmentType.Style) {
                Style s = ((Style) v);
                DefaultAttributeWithContext a = buildAttributeWithContext(s.getName(), s.getSegments());
                b.add(a);
                w += a.getWidth();
                sw += a.getWidth();
            } else {
                DefaultAttributeWithContext a = new DefaultAttributeWithContext.Builder().build(1);
                b.add(a);
                w++;
                sw++;
            }
            if (trimEnd && i == end) {
                DefaultAttributeWithContext.Builder c = b;
                b = new DefaultAttributeWithContext.Builder();
                b.add(c.build(sw));
                sw = 0;
            }
            i++;
        }
        return b.build(w);
    }

    private static boolean calculateSignificantContent(
        Iterable<Segment> segments,
        Context context,
        RowDataProperties rdp
    ) {
        for (Segment s : segments) {
            switch (s.getSegmentType()) {
                case Marker:
                case Anchor:
                case Identifier:
                    // continue
                    break;
                case Evaluate:
                    if (!((Evaluate) s).getExpression().render(context).isEmpty()) {
                        return true;
                    }
                    break;
                case Text:
                    if (!((TextSegment) s).getText().isEmpty()) {
                        return true;
                    }
                    break;
                case Style:
                    if (!calculateSignificantContent(((Style) s).getSegments(), context, rdp)) {
                        break;
                    }
                    return true;
                case NewLine:
                case Leader:
                case PageReference:
                case MarkerReference:
                default:
                    return true;
            }
        }
        return rdp.getUnderlineStyle() != null;
    }

    private void initFields() {
        segmentIndex = 0;
        currentRow = null;
        currentLeader = null;
        nextLeaders.discardAllLeaders();
        layoutOrApplyAfterLeader = null;
        item = processorContext.getRowDataProps().getListItem();
        unusedLeft = processorContext.getFlowWidth();
        unusedRight = processorContext.getFlowWidth();
        rowsFlushed = false;
        current = null;
        closed = false;
        if (blockId != null && !"".equals(blockId)) {
            groupIdentifiers.add(blockId);
        }
        // reset resolved values and (re)set resolvers
        for (Segment s : segments) {
            switch (s.getSegmentType()) {
                case PageReference: {
                    PageNumberReference prs = (PageNumberReference) s;
                    prs.setResolver(pagenumResolver);
                    break;
                }
                case MarkerReference: {
                    MarkerReferenceSegment mrs = (MarkerReferenceSegment) s;
                    mrs.setResolver(markerRefResolver);
                    break;
                }
                case Evaluate: {
                    Evaluate e = (Evaluate) s;
                    e.setResolver(expressionResolver);
                    break;
                }
                case Leader: {
                    LeaderSegment ls = (LeaderSegment) s;
                    // translate pattern
                    String pattern = ls.getPattern();
                    try {
                        pattern = processorContext
                            .getFormatterContext()
                            .getTranslator(ls.getTextProperties().getTranslationMode())
                            .translate(Translatable.text(pattern).build()).getTranslatedRemainder();
                    } catch (TranslationException e) {
                        throw new RuntimeException(e);
                    }
                    // add to leader manager
                    nextLeaders.addLeader(
                        new Leader.Builder()
                                  .pattern(pattern)
                                  .position(ls.getPosition())
                                  .align(ls.getAlignment())
                                  .build());
                    break;
                }
                default:
            }
        }
        // produce group markers and anchors
        getNext(false, LineProperties.DEFAULT);
    }

    private boolean couldTriggerNewRow() {
        if (!hasMoreSegments()) {
            //There's a lot of conditions to keep track of here, but hopefully we can simplify later on

            return
                !closed &&
                (
                    currentRow != null ||
                    (rowsFlushed && processorContext.getRowDataProps().getUnderlineStyle() != null) ||
                    currentLeader != null
                );
        }

        return couldTriggerNewRow(segmentIndex);
    }

    private boolean couldTriggerNewRow(int index) {
        Segment s = segments.get(index);
        switch (s.getSegmentType()) {
            case Marker:
            case Anchor:
            case Identifier:
                return false;
            case Evaluate:
                return !((Evaluate) s).getExpression().render(context).isEmpty();
            case Text:
                if (((TextSegment) s).getText().isEmpty()) {
                    TextSegment ts = (TextSegment) s;
                    if (canMergeWithSegmentAtIndex(ts, index + 1)) {
                        return couldTriggerNewRow(index + 1);
                    } else {
                        return false;
                    }
                } else {
                    return true;
                }
            default:
                return true;
        }
    }

    private boolean canMergeWithSegmentAtIndex(TextSegment ts, int index) {
        return    // There's a next segment
            index < segments.size()
            // and that segment is a text segment
            && segments.get(index).getSegmentType() == SegmentType.Text
            // and it has the same properties
            && ((TextSegment) segments.get(index)).getTextProperties().equals(ts.getTextProperties());
    }

    boolean hasMoreData() {
        return
            hasMoreSegments() ||
            !closed ||
            (current != null && current.hasNext());
    }

    private boolean hasMoreSegments() {
        return segmentIndex < segments.size();
    }

    /*
     * Create value for `current' if it is null.
     */
    void prepareNext() {
        if (!hasMoreData()) {
            throw new IllegalStateException();
        }
        if (current == null) {
            if (!hasMoreSegments() && !closed) {
                closed = true;
                current = new CloseResult(layoutLeader());
            } else {
                current = loadNextSegment().orElse(null);
            }
        }
    }

    boolean hasNext() {
        return current != null && current.hasNext();
    }

    public boolean hasSignificantContent() {
        return hasSignificantContent;
    }

    /*
     * If the previous getNext() call returned an empty result, the lineProps argument is expected
     * to be the same as the lineProps argument that was called the previous time.
     */
    Optional<RowImpl> getNext(LineProperties lineProps) {
        return getNext(true, lineProps);
    }

    private Optional<RowImpl> getNext(boolean produceRow, LineProperties lineProps) {
        while (true) {
            if (current != null && current.hasNext()) {
                try {
                    Optional<RowImpl> ret = current.process(lineProps);
                    if (ret.isPresent()) {
                        if (!produceRow) {
                            // there is a test below that verifies that the current segment cannot produce a row result
                            // and the segment was processed under this assumption. If a row has been produced anyway,
                            // that's an error in the code.
                            throw new RuntimeException("Error in code");
                        }
                        return ret;
                    } // else try the next segment.
                } finally {
                    if (!current.hasNext()) {
                        current = null;
                    }
                }
            } else if (hasMoreData()) {
                if (!produceRow && couldTriggerNewRow()) {
                    return Optional.empty();
                }
                prepareNext();
            } else {
                return Optional.empty();
            }
        }
    }

    /*
     * Get the next segment or segments and do one of the following things:
     * - buffer them in `layoutOrApplyAfterLeader'
     * - wrap them (text segments) in a CurrentResult
     * - apply it (anchor, marker, identifier or external-reference segment) to the active row or the block
     * - combine it (newline segment) with previously buffered content in a CurrentResult
     * - save it (leader segment) as `currentLeader' and return previously buffered content as a CurrentResult
     */
    private Optional<CurrentResult> loadNextSegment() {
        Segment s = segments.get(segmentIndex);
        segmentIndex++;
        switch (s.getSegmentType()) {
            case NewLine:
                //flush
                return Optional.of(new NewLineResult(layoutLeader()));
            case Text:
                int len = 1;
                int fromIndex = segmentIndex - 1;
                TextSegment ts = (TextSegment) s;
                while (canMergeWithSegmentAtIndex(ts, segmentIndex)) {
                    len++;
                    segmentIndex++;
                }
                return layoutTextSegment(ts, fromIndex, len);
            case Leader:
                try {
                    if (currentLeader != null) {
                        return layoutLeader();
                    }
                    return Optional.empty();
                } finally {
                    try {
                        currentLeader = nextLeaders.getCurrentLeader();
                    } catch (NoSuchElementException e) {
                        throw new RuntimeException("coding error");
                    }
                    nextLeaders.removeLeader();
                }
            case PageReference:
                return layoutPageSegment((PageNumberReference) s);
            case MarkerReference:
                return layoutMarkerRefSegment((MarkerReferenceSegment) s);
            case Evaluate:
                return layoutEvaluate((Evaluate) s);
            case Marker:
                applyAfterLeader((MarkerSegment) s);
                return Optional.empty();
            case Anchor:
                applyAfterLeader((AnchorSegment) s);
                return Optional.empty();
            case Identifier:
                applyAfterLeader((IdentifierSegment) s);
                return Optional.empty();
            case ExternalReference:
                applyAfterLeader((ExternalReferenceSegment) s);
                return Optional.empty();
            default:
                return Optional.empty();
        }
    }

    /**
     * Flushes the active row and returns it.
     *
     * @return returns the completed row
     */
    private RowImpl flushCurrentRow() {
        if (!rowsFlushed) {
            // Clear group anchors and markers (since we have content, we don't need them)
            currentRow.addAnchors(0, groupAnchors);
            groupAnchors.clear();
            currentRow.addMarkers(0, groupMarkers);
            groupMarkers.clear();
            currentRow.addIdentifiers(0, groupIdentifiers);
            groupIdentifiers.clear();
            for (Object r : pendingExternalReferences)
                currentRow.addExternalReferenceToFront(r);
            pendingExternalReferences.clear();
        }
        RowImpl r = currentRow.build();
        rowsFlushed = true;
        //Make calculations for underlining
        int width = r.getChars().length();
        int left = r.getLeftMargin().getContent().length();
        int right = r.getRightMargin().getContent().length();
        int space = processorContext.getFlowWidth() - width - left - right;
        left += r.getAlignment().getOffset(space);
        right = processorContext.getFlowWidth() - width - left;
        unusedLeft = Math.min(unusedLeft, left);
        unusedRight = Math.min(unusedRight, right);
        currentRow = null;
        return r;
    }

    /*
     * Translate the `length' text segments starting at `fromIndex' and either wrap the result in a
     * CurrentResult or buffer it in `layoutOrApplyAfterLeader'.
     */
    private Optional<CurrentResult> layoutTextSegment(TextSegment ts, int fromIndex, int length) {
        String mode = ts.getTextProperties().getTranslationMode();
        BrailleTranslatorResult btr = null;
        if (!ts.canMakeResult()) {
            int toIndex = fromIndex + length;
            TranslatableWithContext spec = TranslatableWithContext.from(segments, fromIndex, toIndex)
                    .attributes(attr)
                    .build();
            spec = makeContentAfterNextLeaderUnbreakable(spec);
            btr = toResult(spec, mode);
            // Do not cache the braille translation of this text segment if there are preceding or
            // following segments whose values can change, because this may influence the
            // translation of the text segment.
            if (!hasDynamicContent) {
                ts.storeResult(btr);
            }
        } else {
            btr = ts.newResult();
        }
        if (currentLeader != null) {
            layoutAfterLeader(btr);
        } else {
            Leader nextTabStop = nextLeaders.hasLeader() ? nextLeaders.getCurrentLeader() : null;
            CurrentResult current = new CurrentResultImpl(btr, null, nextTabStop, mode);
            return Optional.of(current);
        }
        return Optional.empty();
    }

    private Optional<CurrentResult> layoutPageSegment(PageNumberReference rs) {
        // This is done to reset the state of the PageNumberReference, i.e. to "unfreeze" its
        // value. It is safe to do this because by the time we get here the translator has not had
        // the chance to resolve() the segment yet (the segment has only been available as a
        // FollowingText). Still, it would be nicer if deep copies would be made of the segments
        // when needed, or if the segments would be completely stateless.
        rs.setResolver(pagenumResolver);
        //TODO: translate references using custom language?
        TranslatableWithContext spec;
        spec = TranslatableWithContext.from(segments, segmentIndex - 1)
                .attributes(attr)
                .build();
        spec = makeContentAfterNextLeaderUnbreakable(spec);
        if (currentLeader != null) {
            layoutAfterLeader(spec, null);
        } else {
            String mode = null; // use default translator to translate list label
            BrailleTranslatorResult btr = toResult(spec, null);
            Leader nextTabStop = nextLeaders.hasLeader() ? nextLeaders.getCurrentLeader() : null;
            CurrentResult current = new CurrentResultImpl(btr, null, nextTabStop, mode);
            return Optional.of(current);
        }
        return Optional.empty();
    }

    private Optional<CurrentResult> layoutMarkerRefSegment(MarkerReferenceSegment rs) {
        // This is done to reset the state of the MarkerReference, i.e. to "unfreeze" its
        // value. It is safe to do this because by the time we get here the translator has not had
        // the chance to resolve() the segment yet (the segment has only been available as a
        // FollowingText). Still, it would be nicer if deep copies would be made of the segments
        // when needed, or if the segments would be completely stateless.
        rs.setResolver(markerRefResolver);
        if (!rs.peek().isEmpty()) { // Don't create a new row if the evaluated reference is empty
            TranslatableWithContext spec;
            spec = TranslatableWithContext.from(segments, segmentIndex - 1)
                    .attributes(attr)
                    .build();
            spec = makeContentAfterNextLeaderUnbreakable(spec);
            if (currentLeader != null) {
                layoutAfterLeader(spec, null);
            } else {
                String mode = null; // use default translator to translate list label
                BrailleTranslatorResult btr = toResult(spec, null);
                if (btr.hasNext()) { // Don't create a new row if the evaluated reference is empty
                                     // after applying the style
                    Leader nextTabStop = nextLeaders.hasLeader() ? nextLeaders.getCurrentLeader() : null;
                    CurrentResult current = new CurrentResultImpl(btr, null, nextTabStop, mode);
                    return Optional.of(current);
                }
            }
        }
        return Optional.empty();
    }

    private Optional<CurrentResult> layoutEvaluate(Evaluate e) {
        // This is done to reset the state of the Evaluate, i.e. to "unfreeze" its value. It is safe
        // to do this because by the time we get here the translator has not had the chance to
        // resolve() the segment yet (the segment has only been available as a FollowingText).
        // Still, it would be nicer if deep copies would be made of the segments when needed, or if
        // the segments would be completely stateless.
        e.setResolver(expressionResolver);
        if (!e.peek().isEmpty()) { // Don't create a new row if the evaluated expression is empty
            // Note: this could be handled more generally (also for regular text) in layout().
            TranslatableWithContext spec = TranslatableWithContext.from(segments, segmentIndex - 1)
                    .attributes(attr)
                    .build();
            spec = makeContentAfterNextLeaderUnbreakable(spec);
            if (currentLeader != null) {
                layoutAfterLeader(spec, null);
            } else {
                String mode = null; // use default translator to translate list label
                BrailleTranslatorResult btr = toResult(spec, mode);
                Leader nextTabStop = nextLeaders.hasLeader() ? nextLeaders.getCurrentLeader() : null;
                CurrentResult current = new CurrentResultImpl(btr, null, nextTabStop, mode);
                return Optional.of(current);
            }
        }
        return Optional.empty();
    }

    private void layoutAfterLeader(TranslatableWithContext spec, String mode) {
        layoutAfterLeader(toResult(spec, mode));
    }

    /*
     * Buffer an evaluated segment (BrailleTranslatorResult) in `layoutOrApplyAfterLeader'.
     */
    private void layoutAfterLeader(BrailleTranslatorResult result) {
        if (currentLeader != null) {
            if (layoutOrApplyAfterLeader == null) {
                layoutOrApplyAfterLeader = new AggregatedBrailleTranslatorResult.Builder();
            }
            layoutOrApplyAfterLeader.add(result);
        } else {
            // layoutAfterLeader() should only be called after having checked that there is a
            // leader.
            throw new RuntimeException("Error in code.");
        }
    }

    /*
     * Buffer marker segment in `layoutOrApplyAfterLeader', or if no leader is pending apply it to
     * the active row or the block.
     */
    private void applyAfterLeader(MarkerSegment marker) {
        if (currentLeader != null) {
            if (layoutOrApplyAfterLeader == null) {
                layoutOrApplyAfterLeader = new AggregatedBrailleTranslatorResult.Builder();
            }
            layoutOrApplyAfterLeader.add(marker);
        } else {
            if (currentRow == null) {
                groupMarkers.add(marker);
            } else {
                currentRow.addMarker(marker);
            }
        }
    }

    /*
     * Buffer anchor segment in `layoutOrApplyAfterLeader', or if no leader is pending apply it to
     * the active row or the block.
     */
    private void applyAfterLeader(final AnchorSegment anchor) {
        if (currentLeader != null) {
            if (layoutOrApplyAfterLeader == null) {
                layoutOrApplyAfterLeader = new AggregatedBrailleTranslatorResult.Builder();
            }
            layoutOrApplyAfterLeader.add(anchor);
        } else {
            if (currentRow == null) {
                groupAnchors.add(anchor.getReferenceID());
            } else {
                currentRow.addAnchor(anchor.getReferenceID());
            }
        }
    }

    /*
     * Buffer identifier segment in `layoutOrApplyAfterLeader', or if no leader is pending apply it
     * to the active row or the block.
     */
    private void applyAfterLeader(final IdentifierSegment identifier) {
        if (currentLeader != null) {
            if (layoutOrApplyAfterLeader == null) {
                layoutOrApplyAfterLeader = new AggregatedBrailleTranslatorResult.Builder();
            }
            layoutOrApplyAfterLeader.add(identifier);
        } else {
            if (currentRow == null) {
                groupIdentifiers.add(identifier.getName());
            } else {
                currentRow.addIdentifier(identifier.getName());
            }
        }
    }

    private void applyAfterLeader(final ExternalReferenceSegment reference) {
        if (currentLeader != null) {
            if (layoutOrApplyAfterLeader == null) {
                layoutOrApplyAfterLeader = new AggregatedBrailleTranslatorResult.Builder();
            }
            layoutOrApplyAfterLeader.add(reference);
        } else {
            if (currentRow == null) {
                pendingExternalReferences.add(reference.getExternalReference());
            } else {
                currentRow.addExternalReference(reference.getExternalReference());
            }
        }
    }

    /*
     * If a leader segment is pending (leader manager is not empty), convert
     * `layoutOrApplyAfterLeader' to a CurrentResult and return it.
     */
    private Optional<CurrentResult> layoutLeader() {
        if (currentLeader != null) {
            BrailleTranslatorResult btr;
            String mode = null; // use default translator to translate list label
            if (layoutOrApplyAfterLeader == null) {
                btr = toResult("");
            } else {
                btr = layoutOrApplyAfterLeader.build();
                layoutOrApplyAfterLeader = null;
            }
            Leader l = currentLeader;
            currentLeader = null;
            Leader nextTabStop = nextLeaders.hasLeader() ? nextLeaders.getCurrentLeader() : null;
            CurrentResult current = new CurrentResultImpl(btr, l, nextTabStop, mode);
            return Optional.of(current);
        }
        return Optional.empty();
    }

    private BrailleTranslatorResult toResult(String c) {
        return toResult(
            Translatable.text(
                processorContext.getFormatterContext().getConfiguration().isMarkingCapitalLetters() ?
                c :
                c.toLowerCase()
            ).build(),
            null
        );
    }

    private BrailleTranslatorResult toResult(Translatable spec, String mode) {
        try {
            return processorContext.getFormatterContext().getTranslator(mode).translate(spec);
        } catch (TranslationException e) {
            throw new RuntimeException(e);
        }
    }

    private BrailleTranslatorResult toResult(TranslatableWithContext spec, String mode) {
        try {
            return processorContext.getFormatterContext().getTranslator(mode).translate(spec);
        } catch (TranslationException e) {
            throw new RuntimeException(e);
        }
    }

    void reset() {
        groupAnchors.clear();
        groupMarkers.clear();
        groupIdentifiers.clear();
        pendingExternalReferences.clear();
        initFields();
    }

    /**
     * Get the markers that are not associated with a particular row.
     */
    List<Marker> getGroupMarkers() {
        return groupMarkers;
    }

    /**
     * Get the anchors that are not associated with a particular row.
     */
    List<String> getGroupAnchors() {
        return groupAnchors;
    }

    /**
     * Get the identifiers that are not associated with a particular row.
     */
    List<String> getGroupIdentifiers() {
        return groupIdentifiers;
    }

    void setContext(DefaultContext context) {
        this.context = context;
    }

    private DefaultContext getContext() {
        return context;
    }

    int getForceCount() {
        return forceCount;
    }

    /**
     * Returns true if there is an active (not completed) row in the
     * processor.
     *
     * @return true if there is an active row
     */
    private boolean hasCurrentRow() {
        return currentRow != null;
    }

    /**
     * Starts a new active row. Note that if {@link #hasCurrentRow()} returns
     * true, {@link #flushCurrentRow()} should be called first.
     *
     * @param left  the left margin
     * @param right the right margin
     */
    private void newCurrentRow(MarginProperties left, MarginProperties right) {
        currentRow = processorContext.getRowDataProps().configureNewEmptyRowBuilder(left, right);
    }

    /**
     * Adds to the running force count value.
     *
     * @param value the value to add
     */
    private void addToForceCount(double value) {
        forceCount += value;
    }

    /**
     * Returns true if the block processor has a pending list item.
     *
     * @return true if the block processor has a pending list item, false otherwise
     */
    private boolean hasListItem() {
        return item != null;
    }

    /**
     * Discards the pending list item.
     */
    private void discardListItem() {
        item = null;
    }

    /**
     * Gets the pending list item, or null if {@link #hasListItem()} returns false.
     *
     * @return returns the pending list item, or null
     */
    private ListItem getListItem() {
        Objects.requireNonNull(item);
        return item;
    }

    /**
     * Make all content after the next leader unbreakable if the leader is right-aligned and no
     * newline preceeds it.
     */
    private TranslatableWithContext makeContentAfterNextLeaderUnbreakable(TranslatableWithContext spec) {
        if (nextLeaders.hasLeader()) {
            Leader nextTabStop = nextLeaders.getCurrentLeader();
            if (nextTabStop.getAlignment() == Leader.Alignment.RIGHT) {
                List<FollowingText> followingContent = spec.getFollowingText();
                List<FollowingText> unbreakable = new ArrayList<>();
                for (Iterator<FollowingText> i = followingContent.iterator(); i.hasNext();) {
                    FollowingText t = i.next();
                    if (t instanceof Segment) {
                        Segment s = (Segment) t;
                        switch (s.getSegmentType()) {
                        case NewLine:
                            return spec;
                        case Leader:
                            // start of unbreakable segments
                            unbreakable.add(s);
                            while (i.hasNext()) {
                                t = i.next();
                                if (t instanceof Segment) {
                                    s = (Segment) t;
                                    switch (s.getSegmentType()) {
                                    case NewLine:
                                    case Leader:
                                        // end of unbreakable segments
                                        unbreakable.add(s);
                                        while (i.hasNext()) {
                                            unbreakable.add(i.next());
                                        }
                                        break;
                                    default:
                                        unbreakable.add(s.asUnbreakable());
                                    }
                                } else {
                                    unbreakable.add(t);
                                }
                            }
                            break;
                        default:
                            unbreakable.add(s);
                        }
                    } else {
                        unbreakable.add(t);
                    }
                }
                if (!unbreakable.equals(followingContent)) {
                    TranslatableWithContext origSpec = spec;
                    spec = TranslatableWithContext
                        .text(
                            new TextWithContext() {
                                @Override
                                public List<PrecedingText> getPrecedingText() {
                                    return origSpec.getPrecedingText();
                                }
                                @Override
                                public List<FollowingText> getFollowingText() {
                                    return unbreakable;
                                }
                                @Override
                                public List<ResolvableText> getTextToTranslate() {
                                    return origSpec.getTextToTranslate();
                                }
                            })
                        .attributes(attr)
                        .build();
                }
            }
        }
        return spec;
    }

    /* ========================= */
    /*       Inner classes       */
    /* ========================= */

    private interface CurrentResult {
        boolean hasNext();
        Optional<RowImpl> process(LineProperties lineProps);
    }

    private CurrentResult copy(CurrentResult cr) {
        return cr instanceof CurrentResultImpl
            ? new CurrentResultImpl((CurrentResultImpl) cr)
            : cr instanceof NewLineResult
                ? new NewLineResult((NewLineResult) cr)
                : new CloseResult((CloseResult) cr);
    }

    private static final Pattern softHyphenPattern = Pattern.compile("\u00ad");
    private static final Pattern trailingWsBraillePattern = Pattern.compile("[\\s\u2800]+\\z");

    private class CurrentResultImpl implements CurrentResult {

        private final BrailleTranslatorResult btr;
        /* mode to translate list label */
        private final String mode;
        private boolean first;
        private final LeaderManager leader;
        private final Leader nextTabStop;

        /**
         * @param btr The translation result of a sequence of one or more segments, with as context
         *            all preceding segments and all following segments (or at least the segments up to
         *            the next newline, tab stop, or end of block). "Tab stop" refers to the
         *            position right after a leader in case of left alignment, or in case of right
         *            alignment the position before the first newline or leader after the leader, or
         *            the end of the block if the leader is not followed by any other leaders or
         *            newlines. Centered alignment is treated as left alignment when it comes to
         *            determining the translation context.
         * @param leader The leader that should precede the translation result, or null
         * @param nextTabStop The next tab stop, or null if there is no next tab stop or a newline
         *                    preceeds the next tab stop.
         * @param mode The translation mode for translating list labels and leader patterns
         */
        CurrentResultImpl(BrailleTranslatorResult btr, Leader leader, Leader nextTabStop, String mode) {
            this.btr = btr;
            this.mode = mode;
            this.first = true;
            this.leader = leader != null ? new LeaderManager() : null;
            if (this.leader != null) {
                this.leader.addLeader(leader);
            }
            this.nextTabStop = nextTabStop;
        }

        private CurrentResultImpl(CurrentResultImpl template) {
            this.btr = template.btr.copy();
            this.mode = template.mode;
            this.first = template.first;
            this.leader = template.leader != null ? new LeaderManager(template.leader) : null;
            this.nextTabStop = template.nextTabStop;
        }

        @Override
        public boolean hasNext() {
            return first || btr.hasNext();
        }

        @Override
        public Optional<RowImpl> process(LineProperties lineProps) {
            if (first) {
                first = false;
                return processFirst(lineProps);
            }
            try {
                if (btr.hasNext()) { //LayoutTools.length(chars.toString())>0
                    if (hasCurrentRow()) {
                        return Optional.of(flushCurrentRow());
                    }
                    return startNewRow(
                        btr,
                        "",
                        processorContext.getRowDataProps().getBlockIndent()
                            + processorContext.getRowDataProps().getTextIndent(),
                        processorContext.getRowDataProps().getRightTextIndent(),
                        lineProps
                    );
                }
            } finally {
                if (!btr.hasNext() && btr.supportsMetric(BrailleTranslatorResult.METRIC_FORCED_BREAK)) {
                    addToForceCount(btr.getMetric(BrailleTranslatorResult.METRIC_FORCED_BREAK));
                }
            }
            return Optional.empty();
        }

        private Optional<RowImpl> processFirst(LineProperties lineProps) {
            // process first row, is it a new block or should we continue the current row?
            if (!hasCurrentRow()) {
                // add to left margin
                if (hasListItem()) { //currentListType!=BlockProperties.ListType.NONE) {
                    ListItem item = getListItem();
                    String listLabel;
                    try {
                        listLabel = processorContext.getFormatterContext().getTranslator(mode).translate(
                            Translatable.text(
                                processorContext.getFormatterContext().getConfiguration().isMarkingCapitalLetters() ?
                                item.getLabel() :
                                item.getLabel().toLowerCase()
                            ).build()
                        ).getTranslatedRemainder();
                    } catch (TranslationException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        if (item.getType() == FormattingTypes.ListStyle.PL) {
                            return startNewRow(
                                btr,
                                listLabel,
                                processorContext.getRowDataProps().getBlockIndentParent(),
                                processorContext.getRowDataProps().getRightTextIndent(),
                                lineProps
                            );
                        } else {
                            return startNewRow(
                                btr,
                                listLabel,
                                processorContext.getRowDataProps().getBlockIndent()
                                    + processorContext.getRowDataProps().getFirstLineIndent(),
                                processorContext.getRowDataProps().getRightTextIndent(),
                                lineProps
                            );
                        }
                    } finally {
                        discardListItem();
                    }
                } else {
                    return startNewRow(
                        btr,
                        "",
                        processorContext.getRowDataProps().getBlockIndent()
                            + processorContext.getRowDataProps().getFirstLineIndent(),
                        processorContext.getRowDataProps().getRightTextIndent(),
                        lineProps
                    );
                }
            } else {
                return continueRow(
                    new RowInfo("", processorContext.getAvailable() - lineProps.getReservedWidth()),
                    btr,
                    processorContext.getRowDataProps().getRightTextIndent(),
                    lineProps
                );
            }
        }

        /*
         * Start new active row, possibly with list label in the left margin, and fill it with
         * characters from a BrailleTranslatorResult.
         */
        private Optional<RowImpl> startNewRow(
            BrailleTranslatorResult btr,
            String listLabel,
            int leftIndent,
            int rightIndentIfNotLastRow,
            LineProperties lineProps
        ) {
            if (hasCurrentRow()) {
                // startNewRow() should only be called after having flushed the current row, or
                // after having checked that there is none.
                throw new RuntimeException("Error in code.");
            }
            newCurrentRow(processorContext.getMargins().getLeftMargin(),
                          processorContext.getMargins().getRightMargin());
            return continueRow(
                new RowInfo(
                    getLeftIndentWithLabel(listLabel, leftIndent),
                    processorContext.getAvailable() - lineProps.getReservedWidth()
                ),
                btr,
                rightIndentIfNotLastRow,
                lineProps
            );
        }

        private String getLeftIndentWithLabel(String listLabel, int indent) {
            indent = Math.max(
                // There is one known cause for this calculation to become < 0. That is when an ordered list is so long
                // that the number takes up more space than the indent reserved for it.
                // In that case it is probably best to push the content instead of failing altogether.
                indent - StringTools.length(listLabel),
                0);
            return listLabel + StringTools.fill(processorContext.getSpaceCharacter(), indent);
        }

        /*
         * Update the active row with a RowInfo (indentation and list label) and BrailleTranslatorResult.
         */
        private Optional<RowImpl> continueRow(
            RowInfo row,
            BrailleTranslatorResult btr,
            int rightIndentIfNotLastRow,
            LineProperties lineProps
        ) {
            if (!hasCurrentRow()) {
                // continueRow() should only be called after having checked that there is a current
                // row, or after having created a new one.
                throw new RuntimeException("Error in code.");
            }
            String tabSpace = ""; // leader content
            boolean hasLeader = leader != null && leader.hasLeader();
            int leaderPos = -1; // current (not next) tab stop position

            // if a leader is pending lay it out first
            if (hasLeader) {
                int preTabPos = row.getPreTabPosition(currentRow); // start position of leader
                leaderPos = leader.getLeaderPosition(
                    processorContext.getAvailable() - lineProps.getReservedWidth()
                );
                int align = leader.getLeaderAlign(btr.countRemaining()); // space after leader before tab stop
                if (leaderPos - align < preTabPos) {
                    // if tab position has been passed try on a new row
                    return Optional.ofNullable(flushCurrentRow());
                } else {
                    tabSpace = leader.getLeaderPattern(leaderPos - preTabPos - align); // leader length
                }
            }

            // Size of content already present in row. If called from startNewRow() currentRow does
            // not include the left text indent, otherwise it does.
            int contentLen = StringTools.length(currentRow.getChars());
            int leaderLen = StringTools.length(tabSpace);
            int maxLength = row.getMaxLength(currentRow);
            boolean force = contentLen + leaderLen == 0;
            // The following statements become more understandable with the knowledge that
            // row.available - row.getPreTabPosition(currentRow) == maxLength - contentLen
            Integer availableUntilNextTabStop = nextTabStop != null
                ? nextTabStop.getPosition().makeAbsolute(processorContext.getAvailable())
                  - row.getPreTabPosition(currentRow)
                  - leaderLen
                : null;
            int availableIfLastRow = nextTabStop != null
                ? availableUntilNextTabStop
                : maxLength - contentLen - leaderLen;

            // Flush the row at the end if we have applied a reduced limit (with right-text-indent)
            // and we want to avoid that more content is added on the same row, which might be
            // possible if trailing spaces were trimmed to fit the current result on the row.
            boolean flushRow = false;

            // Check whether we are on the last row of the block. Note that onLastRow only has a
            // meaning if it is true, or when there is a right-text-indent. When there is no
            // right-text-indent, we don't check whether we are on the last row because it doesn't
            // matter. Also note that we make assumptions which may not be true: we may be assuming
            // we are not on the last row, while in fact we are, or we may be assuming we are on
            // the last row, while in fact we aren't.
            boolean onLastRow = false;
            if (rightIndentIfNotLastRow > 0) {
                // We only support the following cases:
                // - The current result starts with a leader and fits on the last row and there are
                //   no following segments. All text, page number reference, marker reference,
                //   evaluate, marker, anchor and identifier segments after a leader are combined
                //   with the leader into a single CurrentResult, so only new line, leader or
                //   external reference segments can immediately follow. Only in case of the two
                //   latter we may be incorrectly assuming we are not on the last row (and therefore
                //   may be using less space than is available).
                if (hasLeader) {
                    if (!hasMoreSegments()) {
                        BrailleTranslatorResult btrCopy = btr.copy();
                        // this takes into account the next tab stop if present
                        btrCopy.nextTranslatedRow(availableIfLastRow, force, false);
                        if (!btrCopy.hasNext()) {
                            onLastRow = true;
                        }
                    }
                // - The current result fits on the row regardless of whether it is the last row or
                //   not. We assume that we are on the last row because it doesn't matter. Only in
                //   the case the current result does not fit on a row with right text indent
                //   applied, but does fit together together with all the following segments on a
                //   row without right text indent applied, we are incorrectly assuming we are not
                //   on the last row.
                } else {
                    BrailleTranslatorResult btrCopy = btr.copy();
                    // this takes into account the next tab stop if present
                    String remainder = btrCopy.nextTranslatedRow(availableIfLastRow, force, false);
                    if (!btrCopy.hasNext()
                        && contentLen + remainder.length() <= maxLength - rightIndentIfNotLastRow) {
                        String wholeRemainder =  btr.copy().nextTranslatedRow(Integer.MAX_VALUE, force, false);
                        if (wholeRemainder.equals(remainder)) {
                            onLastRow = true;
                        } else if (wholeRemainder.startsWith(remainder)) {
                            // should always be the case
                            String discarded = wholeRemainder.substring(remainder.length());
                            if (trailingWsBraillePattern.matcher(discarded).replaceAll("").isEmpty()) {
                                // should always be the case
                                onLastRow = true;
                                if (trailingWsBraillePattern.matcher(remainder).replaceAll("").equals(remainder)) {
                                    // All trailing space was trimmed from the current result, so
                                    // make sure no more content can be added.
                                    flushRow = true;
                                }
                            }
                        }
                    }
                }
                if (!onLastRow) {
                    // The current segment and remainder of the block might not all fit on this row,
                    // but they might fit exactly after trailing spaces are trimmed.
                    flushRow = true;
                }
            }
            // break line
            String next = null;
            RowImpl.Builder externalReferences = new RowImpl.Builder("");
            // space available for putting text
            int available = onLastRow
                ? availableIfLastRow // takes into account the next tab stop if present
                : maxLength - contentLen - leaderLen - rightIndentIfNotLastRow;
            int rightIndent = onLastRow
                ? 0
                : rightIndentIfNotLastRow;
            // If there is a following leader, take into account its tab stop position when line
            // breaking the current result, so that the line breaker can keep it together on the
            // same row as the leader if desired. (If we only take into account the tab stop
            // position when the content after the leader is layed out, it is too late.)
            if (nextTabStop != null
                // if we already think we are on the last row, the available space calculated above
                // already takes into account the tab stop
                && !onLastRow
                // if the tab stop aligns exactly with the right indent limit, the available space
                // calculated above must be right anyway
                && availableUntilNextTabStop != maxLength - contentLen - leaderLen - rightIndentIfNotLastRow
            ) {
                // The actual available space depends on whether we are on the last row or not
                // (which we are never really sure of). Even if, with a certain limit, the result
                // fits entirely on the current row, we don't know whether more content will follow,
                // and whether it will follow on the same row or on the next. All we know is that
                // the line breaker had the opportunity to keep segments together if
                // necessary. Whatever decision we make, we may always be using less space than is
                // available:
                if (availableUntilNextTabStop > maxLength - contentLen - leaderLen - rightIndentIfNotLastRow) {
                    // When the tab stop is to the right of the right indent, we have no other
                    // choice than to use the right indent limit (and we already know that the
                    // result will not fit, see above). If we use the tab stop limit, we can not be
                    // sure that we don't violate the right indent constraint (because we wouldn't
                    // know for sure that we would be on the last row). The consequence is that we
                    // may be using less space than is available if all the remaining content could
                    // have fit on the current (last) row if we would have used the tab stop limit.

                    // (Note that we can assume that the tab stop is always on the last line when it
                    // is to the right of the right indent. If not, there may be cases where the
                    // layout constraint can not be fulfilled, and that would result in an error
                    // when the leader is processed, because we don't loosen one of the constaints
                    // in those cases.)
                } else {
                    // When the tab stop is to the left of the right indent (note that it could be
                    // either on the last line, or not, it does not matter), we have two choices. We
                    // can either use the tab stop limit, with the risk that more content would fit
                    // on the row if we would have used the right indent limit. Or, we can use the
                    // right indent limit, with the risk of getting line breaks between segments
                    // that shouldn't be split. We use the heuristic that if the current result fits
                    // entirely on the current row with the tab stop limit, we use that limit. If
                    // the result was split or moved entirely to the next row, we choose to call the
                    // line breaker again without the tab stop constraint, because we think the risk
                    // of getting a premature line break due to an incorrect tab stop constraint is
                    // greater in this case.
                    BrailleTranslatorResult btrCopy = btr.copy();
                    next = btrCopy.nextTranslatedRow(availableUntilNextTabStop, force, true);
                    if (!next.isEmpty()
                        && !btrCopy.hasNext()
                        && btr.copy().nextTranslatedRow(Integer.MAX_VALUE, force, true).equals(next)) {
                        next = softHyphenPattern.matcher(next).replaceAll("");
                        nextTranslatedRow(btr, Integer.MAX_VALUE, force, true, externalReferences);
                        available = availableUntilNextTabStop;
                    } else {
                        next = null;
                    }
                }
            }
            if (next == null) {
                next = nextTranslatedRow(btr, available, force, lineProps.suppressHyphenation(), externalReferences);
                // don't know if soft hyphens need to be replaced, but we'll keep it for now
                next = softHyphenPattern.matcher(next).replaceAll("");
            }
            if (hasLeader) {

                // If there is a leader, insert it if the content that follows it fits on the line
                // or if there is no following content. It is an error if the leader alignment is
                // right or center and the content that follows it does not fit. If the leader
                // alignment is left just insert any text that fits. If no text fits just insert the
                // leader. It is an error if the leader does not even fit.
                switch (leader.getCurrentLeader().getAlignment()) {
                case CENTER:
                case RIGHT:
                    if (available < 0 || btr.hasNext()) {
                        if (next.isEmpty() && lineProps.getReservedWidth() > 0) {
                            // if width is temporarily reduced try the next line
                            // (This should normally never happen because we already checked above
                            // that all the remaining content fits before the tab stop before
                            // proceding.)
                            return Optional.ofNullable(flushCurrentRow());
                        }
                        int rightMargin = currentRow.getRightMargin().getContent().length();
                        throw new RuntimeException(
                            "Block is too narrow to fit the leader with the text after it ("
                            + "total available width: " + (processorContext.getAvailable() + rightMargin)
                            + ", leader position: " + leaderPos
                            + ", leader alignment: " + leader.getCurrentLeader().getAlignment()
                            + ", text after leader: \"" + next + btr.getTranslatedRemainder() + "\""
                            + (rightIndent > 0 ? ", right text indent: " + rightIndent : "")
                            + (rightMargin > 0 ? ", right margin: " + rightMargin : "")
                            + ")"
                        );
                    }
                    break;
                case LEFT:
                    if (available < 0) {
                        if (next.isEmpty() && lineProps.getReservedWidth() > 0) {
                            // if width is temporarily reduced try the next line
                            return Optional.ofNullable(flushCurrentRow());
                        }
                        int rightMargin = currentRow.getRightMargin().getContent().length();
                        throw new RuntimeException(
                            "Block is too narrow to fit the leader ("
                            + "total available width: " + (processorContext.getAvailable() + rightMargin)
                            + ", leader position: " + leaderPos
                            + (rightIndent > 0 ? ", right text indent: " + rightIndent : "")
                            + (rightMargin > 0 ? ", right margin: " + rightMargin : "")
                            + ")"
                        );
                    }
                }
                if (!row.getLeftIndent().isEmpty()) {
                    if (!currentRow.getChars().isEmpty()) {
                        // This should not happen because continueRow is either called from
                        // startNewRow, with currentRow empty, or from processFirst, without any
                        // leftIndent.
                        throw new IllegalStateException("Coding error");
                    }
                    currentRow.append(row.getLeftIndent());
                }
                currentRow.append(tabSpace)
                          .addExternalReferences(externalReferences)
                          .append(next);
                if (!tabSpace.isEmpty()) {
                    currentRow.leaderSpace(currentRow.getLeaderSpace() + tabSpace.length());
                }
                // tabSpace has been inserted, discard the leader now
                leader.removeLeader();
            } else if (!next.isEmpty()) {

                // If there is no leader, just insert any content that fits on the line.
                if (!row.getLeftIndent().isEmpty()) {
                    if (!currentRow.getChars().isEmpty()) {
                        throw new IllegalStateException("Coding error");
                    }
                    currentRow.append(row.getLeftIndent());
                }
                currentRow.addExternalReferences(externalReferences)
                          .append(next);
            } else if (available < 0 || (available == 0 && contentLen == 0 && btr.hasNext())) {

                // If no text fits on the line because there is no available space, this is either
                // because the previous segment filled up the row completely, in which case the row
                // will be flushed next, or if a new row was started it's because there is no space
                // between the left and right margin edges for text and left and right text indent,
                // in which case we need to abort in order to avoid an endless loop.
                int leftMargin = currentRow.getLeftMargin().getContent().length();
                int leftIndent = row.getLeftIndent().length();
                int rightMargin = currentRow.getRightMargin().getContent().length();
                int reservedCells = lineProps.getReservedWidth();
                throw new RuntimeException(
                    "Block is too narrow to contain any text ("
                    + "total available width: " + (processorContext.getAvailable() + rightMargin)
                    + (leftMargin > 0 ? ", left margin: " + leftMargin : "")
                    + (leftIndent > 0 ? ", left text indent: " + leftIndent : "")
                    + (rightIndent > 0 ? ", right text indent: " + rightIndent : "")
                    + (rightMargin > 0 ? ", right margin: " + rightMargin : "")
                    + (reservedCells > 0 ? ", reserved cells: " + reservedCells : "")
                    + ")"
                );
            } else {
                if (!row.getLeftIndent().isEmpty()) {
                    if (!currentRow.getChars().isEmpty()) {
                        throw new IllegalStateException("Coding error");
                    }
                    currentRow.addExternalReferences(externalReferences)
                              .append(row.getLeftIndent());
                } else {
                    currentRow.trimTrailingWs();
                }
            }
            if (btr instanceof AggregatedBrailleTranslatorResult) {
                AggregatedBrailleTranslatorResult abtr = ((AggregatedBrailleTranslatorResult) btr);
                currentRow.addMarkers(abtr.getMarkers());
                currentRow.addAnchors(abtr.getAnchors());
                currentRow.addIdentifiers(abtr.getIdentifiers());
                abtr.clearPending();
            }
            if (flushRow
                // if btr has more content, the row will be flushed anyway
                && !btr.hasNext()) {
                return Optional.ofNullable(flushCurrentRow());
            }
            // Returning empty value means that currentRow has been updated but we don't want to
            // flush it yet because a next segment might add to the same row.
            return Optional.empty();
        }
    }

    private String nextTranslatedRow(BrailleTranslatorResult btr, int limit, boolean force, boolean wholeWordsOnly, RowImpl.Builder context) {
        if (btr instanceof AggregatedBrailleTranslatorResult) {
            return ((AggregatedBrailleTranslatorResult) btr).nextTranslatedRow(limit, force, wholeWordsOnly, context);
        } else {
            return btr.nextTranslatedRow(limit, force, wholeWordsOnly);
        }
    }

    private class NewLineResult implements CurrentResult {

        private boolean newLine;
        private Optional<CurrentResult> before;

        NewLineResult(Optional<CurrentResult> before) {
            this.before = before;
            this.newLine = true;
        }

        private NewLineResult(NewLineResult template) {
            if (template.before.isPresent()) {
                this.before = Optional.of(copy(template.before.get()));
            }
            this.newLine = template.newLine;
        }

        @Override
        public boolean hasNext() {
            return before.isPresent() && before.get().hasNext() || newLine;
        }

        @Override
        public Optional<RowImpl> process(LineProperties lineProps) {
            if (before.isPresent() && before.get().hasNext()) {
                return before.get().process(lineProps);
            } else if (newLine) {
                newLine = false;
                try {
                    if (hasCurrentRow()) {
                        return Optional.of(flushCurrentRow());
                    }
                } finally {
                    MarginProperties ret = new MarginProperties(
                        processorContext.getMargins().getLeftMargin().getContent() + StringTools.fill(
                            processorContext.getSpaceCharacter(),
                            processorContext.getRowDataProps().getTextIndent()
                        ),
                        processorContext.getMargins().getLeftMargin().isSpaceOnly()
                    );
                    newCurrentRow(ret, processorContext.getMargins().getRightMargin());
                }
            }
            return Optional.empty();
        }
    }

    private class CloseResult implements CurrentResult {

        private Optional<CurrentResult> before;
        private boolean doFlush;
        private boolean doUnderline;

        CloseResult(Optional<CurrentResult> before) {
            this.before = before;
            this.doFlush = true;
            this.doUnderline = processorContext.getRowDataProps().getUnderlineStyle() != null;
        }

        private CloseResult(CloseResult template) {
            if (template.before.isPresent()) {
                this.before = Optional.of(copy(template.before.get()));
            } else {
                this.before = Optional.empty();
            }
            this.doFlush = template.doFlush;
            this.doUnderline = template.doUnderline;
        }

        @Override
        public boolean hasNext() {
            return before.isPresent() && before.get().hasNext() || doFlush || (rowsFlushed && doUnderline);
        }

        @Override
        public Optional<RowImpl> process(LineProperties lineProps) {
            if (before.isPresent() && before.get().hasNext()) {
                return before.get().process(lineProps);
            } else if (doFlush) {
                doFlush = false;
                if (hasCurrentRow()) {
                    return Optional.of(flushCurrentRow());
                }
            } else if (rowsFlushed && doUnderline) {
                doUnderline = false;
                if (
                    unusedLeft < processorContext.getMargins().getLeftMargin().getContent().length() ||
                    unusedRight < processorContext.getMargins().getRightMargin().getContent().length()
                ) {
                    throw new RuntimeException("coding error");
                }
                return Optional.of(
                        new RowImpl.Builder(
                            StringTools.fill(
                                    processorContext.getSpaceCharacter(),
                                    unusedLeft - processorContext.getMargins().getLeftMargin().getContent().length()
                            ) +
                            StringTools.fill(
                                processorContext.getRowDataProps().getUnderlineStyle(),
                                processorContext.getFlowWidth() - unusedLeft - unusedRight
                            )
                        )
                        .leftMargin(processorContext.getMargins().getLeftMargin())
                        .rightMargin(processorContext.getMargins().getRightMargin())
                        .adjustedForMargin(true)
                        .build());
            }
            return Optional.empty();
        }
    }
}
