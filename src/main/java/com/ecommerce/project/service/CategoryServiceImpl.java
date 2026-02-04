package com.ecommerce.project.service;

import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

  //  private List<Category> categories =new ArrayList<>();
  //  private Long nextId= 1L;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage =categoryRepository.findAll(pageDetails);
        List<Category> allCategories = categoryPage.getContent();
        //if(allCategories.isEmpty())  this also valid
        if(allCategories.size() == 0){
            throw  new APIException("No Category created till now.");
        }

        List<CategoryDTO> categoryDTOS = allCategories.stream()
                .map(category -> modelMapper.map(category,CategoryDTO.class)).toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPagerNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());

        return categoryResponse;
        //return categoryRepository.findAll();
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
       Category category = modelMapper.map( categoryDTO, Category.class);
       Category CategoryFromDb = categoryRepository.findByCategoryName(category.getCategoryName());
       if(CategoryFromDb != null){
           throw  new APIException("Category with the name "+ category.getCategoryName()+ " already exists !!!");
       }
      //   category.setCategoryId(nextId++);
        Category savedCategory  =  categoryRepository.save(category);
       CategoryDTO savedCategoryDTO = modelMapper.map(savedCategory, CategoryDTO.class);
      return savedCategoryDTO;
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));


        categoryRepository.delete(category);
        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    public CategoryDTO upadateCategory(CategoryDTO categoryDTO, Long categoryId) {
       // Optional<Category> savedCategoryOptional = categoryRepository.findById(categoryId);
        Category category = modelMapper.map( categoryDTO, Category.class);
        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

        category.setCategoryId(categoryId);
        savedCategory = categoryRepository.save(category);
        CategoryDTO savedCategoryDTO = modelMapper.map( savedCategory , CategoryDTO.class);
        return savedCategoryDTO;

    }

}
