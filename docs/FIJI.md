# 3D Objects Counter - StarDist

Separate touching nuclei through a stack.

[Run in Fiji](#run-in-fiji) | [Read and save results](#read-and-save-results) | [Worked example](#worked-example) | [Automation](#automation) | [Numerical results and CSV](Analysis.md)

## Install

In Fiji open **Help > Update... > Manage update sites**. Enable the site at `https://sites.imagej.net/3DObjectsCounter-StarDist/` or add it with **Add unlisted site**. Apply changes and restart Fiji. Check for **Analyze > 3D Objects Counter - StarDist**.

## Prepare your data

Open a fluorescence Z-stack. Check voxel spacing in Image > Properties before measuring volume.

## Run in Fiji

1. Open **Analyze > 3D Objects Counter - StarDist**.
2. Select the detection channel and Fluorescence nuclei (default).
3. Preview individual slices, then inspect the linked objects in the stack. Enable label saving to reuse the segmentation.

## Settings

Probability filters weak detections. Overlap controls competing detections within a slice. Linking joins detections across slices. Minimum slices removes short tracks.

## Read and save results

Use the object number to match measurements to the labelled voxels. Count each linked object once across Z. Save the label image as TIFF and the measurements from the table with File > Save As.

## Worked example

Try a stack with a single nucleus visible on three consecutive slices. Inspect its label on each slice. A successful link yields one object with the same ID across all three.

### Example output

The image contains four bright blocks on three consecutive planes. The bundled versatile fluorescence model found four objects. Their outlines are predictions, so their measured volumes can differ from the 192 voxels in each input block. Compare the detections with the input before interpreting the number as a cell count.

| Label | Slices | Volume (pixel^3) | Mean | Detector_Quality_Mean |
| --- | --- | --- | --- | --- |
| 1 | 3 | 222 | 167.568 | 0.709 |
| 2 | 3 | 219 | 84.932 | 0.796 |
| 4 | 3 | 204 | 43.382 | 0.831 |

[Reproduce this table with the practice script](Analysis.md#worked-example).

## Automation

[Run a self-contained Groovy example and export measurements](Analysis.md).

Open **Plugins > New > Macro** in Fiji. Activate a fluorescence stack. This uses channel 1 and excludes objects touching the edges. Paste the command and choose **Run**.

```java
run("3D Objects Counter - StarDist",
    "channel=1 model=versatile_fluo probability=0.5 overlap=0.4 " +
    "linking_distance=5.0 gap_distance=5.0 slice_gap=1 min_slices=1 " +
    "min=10 " +
    "exclude_edges save_labels hide_summary");
```

## Troubleshooting

If one nucleus has multiple IDs, check slice detections before increasing the linking distance. A larger distance can also join neighbours.

## Command reference

- **Analyze > 3D Objects Counter - StarDist**
- **Analyze > 3D Objects Counter - StarDist Batch...**
- **Analyze > 3D Objects Counter - StarDist Options...**
