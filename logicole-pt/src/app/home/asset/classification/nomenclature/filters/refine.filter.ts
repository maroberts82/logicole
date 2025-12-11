'use strict';

import {NomenclatureSearch} from '../models/nomenclature-search.model';

export default function Refine() {
    return function (input: Array<NomenclatureSearch>, selections: Array<any>, targetSelection: string, targetColumn: string, matchType: string): Array<any> {
        const out = [];
        if (!input || input.length === 0 || !selections || selections.length === 0) {
            return input;
        }
        return out;
    };
}
