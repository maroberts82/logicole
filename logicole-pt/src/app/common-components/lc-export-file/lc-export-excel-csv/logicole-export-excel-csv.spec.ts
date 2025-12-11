/* eslint-disable @typescript-eslint/no-unused-vars */

import {CsvConfigConsts} from 'angular7-csv/dist/Angular-csv';
import {LogicoleExportExcelCsv} from './logicole-export-excel-csv';
//
// This code was copied from the AngularCsv class and is modified here to support
// writing a CSV file in a special format known to Excel so text fields with all numbers
// will not get automatically converted to a number or scientific notation.
//
// Excel will leave string fields surrounded with =" and " untouched, which will preserve
// leading zeroes in the spreadsheet display.
//
// Note that the original AngularCsv code was left as intact as possible while supporting the
// generation of the alternate Excel-friendly CSV - hence, some variable and method names reflect
// csv even though the class generates an alternate CSV output.
//
// The original AngularCsv class also had several lint errors that were fixed in this class.
//

describe('Component: LogicoleExportExcelCsv', () => {


    it('should create an file with name My_Report.csv', () => {
        const component = new LogicoleExportExcelCsv([{name: 'test', age: 20}], 'My Report');
        expect(component).toBeTruthy();
    });

    it('should return correct order', () => {
        const component = new LogicoleExportExcelCsv([{name: 'test', age: 20, id: '000055'}], 'My Report', {useBom: false});
        const csv = component['csv'];
        const csv_rows = csv.split(CsvConfigConsts.EOL);
        const first_row = csv_rows[0].split(',');
        expect(first_row[0]).toEqual('="test"');
        expect(first_row[1]).toEqual('' + 20);
        expect(first_row[2]).toEqual('="000055"');
    });

    it('should return csv with name', () => {
        const component = new LogicoleExportExcelCsv([{name: 'test', age: 20}], 'My Report', {showTitle: true, useBom: false});
        const csv = component['csv'];
        const title = csv.split(CsvConfigConsts.EOL)[0];
        expect(title).toEqual('My Report');
    });

    it('should return csv file with tab overriding custom field separator', () => {
        const component = new LogicoleExportExcelCsv([{name: 'test', age: 20}], 'My Report', {useBom: false,
            fieldSeparator: ';'});
        const csv = component['csv'];
        const first_row = csv.split(CsvConfigConsts.EOL)[0];
        expect(first_row.split(';').length).toBe(1);
        expect(first_row.split(',').length).toBe(2);
    });

    it('should return csv file with correct header labels', () => {
        const component = new LogicoleExportExcelCsv([{name: 'test', age: 20}], 'My Report', {
            useBom: false,
            showLabels: true,
            headers: ['name', 'age'],
            fieldSeparator: ','
        });
        const csv = component['csv'];
        const labels = csv.split(CsvConfigConsts.EOL)[0].split(',');
        expect(labels[0]).toEqual('="name"');
        expect(labels[1]).toEqual('="age"');
    });

    it('should return nulls as empty strings if the options is selected', () => {
        const component = new LogicoleExportExcelCsv([{name: null, age: null}], 'My Report', {useBom: false,
            nullToEmptyString: true});
        const csv = component['csv'];
        const csv_rows = csv.split(CsvConfigConsts.EOL);
        const first_row = csv_rows[0].replace(/"/g, '').split(',');
        expect(first_row[0]).toEqual('');
        expect(first_row[1]).toBe('');

    });
});
