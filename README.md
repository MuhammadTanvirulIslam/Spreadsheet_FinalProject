# Java Spreadsheet Project

## Summary:

The application allows users to create spreadsheets, store and modify cell contents, perform calculations using formulas, and save or load spreadsheet files. It also supports cell references, functions, ranges, and automatic recalculation of dependent cells.

## Main Features

- Store numbers, text and formulas in cells
- Perform arithmetic operations (+, -, *, /)
- Evaluate formulas using cell references such as =A1+B1
- Support (SUM, AVERAGE, MIN, and MAX) functions
- Support cell ranges such as =SUM(A1:A5)
- Automatically update formula results when referenced cells change
- Save and load spreadsheet data in S2V (Semicolon Separated Values) format
- Display spreadsheet contents in table format

## Menu Options

The application provides the following console menu:

```text
=== SPREADSHEET PROJECT ===
1. Set / update / clear cell content
2. View raw cell content
3. List populated cells
4. Save spreadsheet (.s2v)
5. Load spreadsheet (.s2v)
6. Get numeric cell value
7. Get textual cell value
8. Show table (raw or evaluated)
9. Create new empty spreadsheet
0. Exit
```

### Description of Menu Options

**1. Set / Update / Clear Cell Content**

Allows users to enter or modify numbers, text and formulas in a specific cell. Users can also clear existing cell contents

**2. View Raw Cell Content**

Displays the original content of a cell without performing calculations. For example, a cell containing =A1+5 will display the formula itself

**3. List Populated Cells**

Displays all cells that contain data, along with their addresses and original contents.

**4. Save Spreadsheet (.s2v)**

Saves the spreadsheet to an S2V file, using semicolons to separate cell contents

**5. Load Spreadsheet (.s2v)**

Loads a previously saved spreadsheet file and restores its cell contents and formulas

**6. Get Numeric Cell Value**

Returns the calculated numeric value of a cell. For example, =10+20 returns 30.

**7. Get Textual Cell Value**

Returns the value of a cell as text. Numbers and calculated formula results are converted into their textual representations.

**8. Show Table (Raw or Evaluated)**

Displays multiple cells in a table format. Users can choose between viewing original cell contents or calculated values.

**9. Create New Empty Spreadsheet**

Creates a new blank spreadsheet, replacing the currently active spreadsheet.

**0. Exit**

Closes the application.

## Supported Formulas
```text
| Formula     | Result    |
|---------    |--------   |
| =12*4+5         | 53    |
| =SUM(10;20;30)  | 60    | 
| =AVERAGE(10;20;30)` | 20 |
| =MAX(10;20;30)` | 30     |
| =MIN(10;20;30)  | 10     |  
| =SUM(A1:A5)     | Sum of values from A1 to A5 |
| =A1+B1          | Addition of values from A1 and B1 |
```

## Note:
*If needed I will update and improve the project based on feedback*

