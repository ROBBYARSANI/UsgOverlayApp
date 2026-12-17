# 01 Document Baseline

## Source of truth

- Source: `Progres_PA.docx` in the workspace root.
- File size: 3,662,811 bytes.
- SHA-256 before and after audit: `7EA3789852ED388D31C925211689B942D5493AF324083252BD512EF208CFF8CC`.
- Working copy used: `Progres_PA_Final_Revisi.docx`; the source was not overwritten.

## Structural inventory before revision

| Item | Observed value |
|---|---:|
| Main-story paragraphs | 1,031 |
| Tables | 34 |
| Drawings | 20 |
| OMML math objects | 94 |
| Sections | 6 |
| Caption paragraphs | 31 |
| Citation-like markers | 115 raw markers, including tensor shapes that are not citations |
| Bibliography entries | 19, numbered [26]-[44] |

The document contains BAB 1 through BAB 5, a bibliography, and appendices. The custom heading/caption styles and embedded figures were preserved. There is no live table-of-contents field or REF field in the source. The source had no comments or tracked changes.

## Baseline risk

The bibliography started at [26] while body citations [1]-[25] remained present. This was the highest document-integrity issue because 18 cited identifiers did not have a visible bibliography entry. Two visible bibliography entries ([28] and [36]) had no in-document use.
