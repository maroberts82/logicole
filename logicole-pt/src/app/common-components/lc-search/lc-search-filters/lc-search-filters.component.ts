import {Component, EventEmitter, Input, Output, QueryList, ViewChildren} from '@angular/core';
import {LcFacetComponent} from '../lc-facet/lc-facet.component';
import {FacetOption} from '../../../models/facet-option.model';
import {LcCategoryComponent} from '../lc-category/lc-category.component';
import {CategoryOption} from '../../../models/category-option.model';
import {CategoryBreadcrumb} from './models/category-breadcrumb';

@Component({
  selector: 'lc-search-filters',
  templateUrl: './lc-search-filters.component.html',
  styleUrls: ['./lc-search-filters.component.scss']
})
export class LcSearchFiltersComponent {

  @Input() public categories: Array<any>;
  @Input() public facets: Array<any>;
  @Input() public showSearchWithinResults: boolean = true;
  @Output() public searchFiltersUpdated: EventEmitter<FacetOption[]> = new EventEmitter<FacetOption[]>();
  private secondarySearchFilter: any = null;
  public secondarySearchBreadcrumb: string = '';

  @ViewChildren(LcCategoryComponent)
  private categoryComponents: QueryList<LcCategoryComponent>;
  @ViewChildren(LcFacetComponent)
  private facetComponents: QueryList<LcFacetComponent>;

  public selectedCategoryBreadcrumbs: Array<CategoryBreadcrumb> = [];
  public selectedFacetOptions: Array<FacetOption> = [];

  private lastFacetOptionUpdated: FacetOption;

  public searchWithinResultsInput: string;
  public searchWithinResultsKeywords: Array<string> = [];
  public hasResults: boolean;

  constructor() {
  }

  public updateSearchFilters(aggregations: any, searchResultLength: number): void {
    if (this.categories) {
      this.populateCategories(aggregations, searchResultLength);
    }
    if (this.facets) {
      this.populateFacets(aggregations);
    }
  }

  private populateCategories(aggregations: any, searchResultLength: number): void {
    const numberOfCategoriesWithSelections = this.categoryComponents.filter(category => category.selectedCategoryOptions.length > 0).length;
    this.categoryComponents.forEach(category => {
      category.populate(numberOfCategoriesWithSelections, aggregations, searchResultLength);
    });
  }

  private populateFacets(aggregations: any): void {
    this.facetComponents.forEach(facet => {
      facet.populateFacet(aggregations, this.lastFacetOptionUpdated);
    });
    this.hasResults = this.facetComponents.filter(facet => facet.facetOptions.length > 0).length > 0;
  }

  public buildFilters(): Array<any> {
    const filters = [];

    if (this.secondarySearchFilter) {
      filters.push(this.secondarySearchFilter);
    } else {
      if (this.categoryComponents){
        this.categoryComponents.forEach(category => {
          const categoryFilter = category.buildFilters();
          if (categoryFilter['fieldValues'].length) {
            filters.push(categoryFilter);
          }
        });
      }

      if (this.facetComponents) {
        this.facetComponents.forEach(facet => {
          const facetFilter = facet.buildFilters();
          if (facetFilter['fieldValues'].length) {
            filters.push(facetFilter);
          }
        });
      }
    }

    return filters;
  }

  public clear(): void {
    this.reset();
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public setFacetOptionSelected(facetOption: FacetOption) {
    this.facetComponents.filter(facetComponent => facetComponent.configuration.displayLabel === facetOption.type).forEach(componet => {
        componet.setFacetOptionSelected(facetOption);
      });
  }

  public categoryOptionClicked(option: CategoryOption): void {
    let categoryBreadcrumb: CategoryBreadcrumb = this.selectedCategoryBreadcrumbs.find(categoryBreadcrumb => categoryBreadcrumb.type === option.type);
    if (categoryBreadcrumb) {
      if (option.level === 0) {
        categoryBreadcrumb.selectedOptions = [];
      } else {
        const greatestLevel = categoryBreadcrumb.selectedOptions[categoryBreadcrumb.selectedOptions.length - 1].level;
        if (greatestLevel >= option.level) {
          categoryBreadcrumb.selectedOptions = categoryBreadcrumb.selectedOptions.slice(0, option.level);
        }
      }
    } else {
      categoryBreadcrumb = new CategoryBreadcrumb();
      categoryBreadcrumb.type = option.type;
      this.selectedCategoryBreadcrumbs.push(categoryBreadcrumb);
    }

    if (option.isSelected) {
      categoryBreadcrumb.selectedOptions.push(option);
    } else {
      if (categoryBreadcrumb.selectedOptions.length === 0) {
        const index = this.selectedCategoryBreadcrumbs.findIndex(categoryBreadcrumb => categoryBreadcrumb.type === option.type);
        this.selectedCategoryBreadcrumbs.splice(index, 1);
      }
    }
    this.searchFiltersUpdated.emit();
  }

  public clearCategoryBreadcrumb(categoryBreadcrumb: CategoryBreadcrumb): void {
    this.removeCategoryBreadcrumb(categoryBreadcrumb);
    this.removeSelectedCategoryOptionsFromChildCategory(categoryBreadcrumb.type);
    this.searchFiltersUpdated.emit();
  }

  private removeCategoryBreadcrumb(categoryBreadcrumb: CategoryBreadcrumb): void {
    const index = this.selectedCategoryBreadcrumbs.findIndex(breadcrumb => breadcrumb.type === categoryBreadcrumb.type);
    this.selectedCategoryBreadcrumbs.splice(index, 1);
  }

  private removeSelectedCategoryOptionsFromChildCategory(categoryType: string): void {
    this.categoryComponents.find(category => category.configuration.displayLabel === categoryType).initialize();
  }

  public facetOptionClicked(option: FacetOption): void {
    this.processFacetOption(option);
    this.lastFacetOptionUpdated = option;
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public processFacetOption(option) {
    if (option.selected) {
      if (this.selectedFacetOptions.filter(facet => facet === option ).length === 0) {
        this.selectedFacetOptions.push(option);
      }
    } else {
      this.removeFacetOption(option);
    }
  }

  private removeFacetOption(option: FacetOption): void {
    const findIndex = this.selectedFacetOptions.findIndex(facetOption => facetOption.type === option.type && facetOption.value === option.value);
    this.selectedFacetOptions.splice(findIndex, 1);
  }

  public clearFacetOption(option: FacetOption): void {
    this.removeFacetOption(option);
    this.removeSelectedFacetOptionFromChildFacet(option);
    this.lastFacetOptionUpdated = option;
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  private removeSelectedFacetOptionFromChildFacet(option: FacetOption): void {
    this.facetComponents.filter(facet => facet.configuration.displayLabel === option.type).forEach(facet => facet.clearSelectedFacetOption(option));
  }

  public categoryOptionsCleared(categoryType: string): void {
    const findIndex = this.selectedCategoryBreadcrumbs.findIndex(categoryBreadcrumb => categoryBreadcrumb.type === categoryType);
    this.selectedCategoryBreadcrumbs.splice(findIndex, 1);
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public facetOptionsCleared(options: Array<FacetOption>): void {
    const newArray = [];
    this.selectedFacetOptions.forEach(selectedOption => {
      const findIndex = options.findIndex(option => option.type === selectedOption.type && option.value === selectedOption.value);
      if (findIndex < 0) {
        newArray.push(selectedOption);
      }
    });
    this.selectedFacetOptions = newArray;
    this.lastFacetOptionUpdated = options[0];
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public addKeywordToSearchWithinResults(): void {
    if (this.searchWithinResultsInput) {
      this.searchWithinResultsKeywords.push(this.searchWithinResultsInput);
      this.searchFiltersUpdated.emit(this.selectedFacetOptions);
    }

    this.searchWithinResultsInput = '';
  }

  public submitSecondarySearch(fields: Array<string>, object: any): void {
    const fieldValues: any[] = [];
    for (let i = 0; i < fields.length; i++) {
      const categoryField = fields[i];
      const categoryFieldValue = object[fields[i]];
      const fieldValue: any = {'field': categoryField, 'value': categoryFieldValue};
      fieldValues.push(fieldValue);
      this.secondarySearchBreadcrumb += categoryFieldValue + ': ';
    }

    this.secondarySearchFilter = {
      'operator': 'and',
      'fieldValues': fieldValues
    };
  }

  public clearSecondarySearchBreadcrumb(): void {
    this.secondarySearchFilter = null;
    this.secondarySearchBreadcrumb = '';
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public clearKeyword(keyword: string): void {
    const keywordIndex = this.searchWithinResultsKeywords.findIndex(word => word === keyword);
    this.searchWithinResultsKeywords.splice(keywordIndex, 1);
    this.searchFiltersUpdated.emit(this.selectedFacetOptions);
  }

  public reset(): void {
    this.hasResults = false;
    this.selectedCategoryBreadcrumbs = [];
    this.selectedFacetOptions = [];
    this.secondarySearchBreadcrumb = '';
    this.searchWithinResultsKeywords = [];
    this.lastFacetOptionUpdated = null;

    if (this.categoryComponents){
      this.categoryComponents.forEach(category => category.initialize());
    }

    if (this.facetComponents){
      this.facetComponents.forEach(facet => facet.facetOptions = []);
    }
  }

}
