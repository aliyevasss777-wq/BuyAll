package com.example.app.application.usecase;
import com.example.app.domain.entity.*;
import com.example.app.domain.repository.ClothingRepository;
import com.example.app.domain.BusinessException;
import com.example.app.application.dto.ClothingDto;
import java.util.*;
public final class ClothingService implements ClothingUseCase {
    private final ClothingRepository repository;
    public ClothingService(ClothingRepository repository){this.repository=repository;}
    public List<Clothing> search(String query,String category,int sort) throws BusinessException {
        List<Clothing> result=new ArrayList<>();String q=query.toLowerCase(Locale.ROOT);
        for(Clothing c:repository.findAll())if((c.getName()+" "+c.getDescription()+" "+c.getSeller()).toLowerCase(Locale.ROOT).contains(q)&&(category.equals("Все")||c.getCategory().equals(category)))result.add(c);
        Comparator<Clothing> comparator = switch (sort) {
            case 1 -> Comparator.comparing(Clothing::getPrice);
            case 2 -> Comparator.comparing(Clothing::getPrice).reversed();
            default -> Comparator.comparing(Clothing::getName, String.CASE_INSENSITIVE_ORDER);
        };
        result.sort(comparator);return result;
    }
    public Set<String> categories() throws BusinessException {Set<String> result=new TreeSet<>();for(Clothing c:repository.findAll())result.add(c.getCategory());return result;}
    public Clothing get(long id) throws BusinessException {return repository.findById(id).orElseThrow(()->new BusinessException("Объявление не найдено"));}
    private Clothing from(long id,long sellerId,String seller,ClothingDto d){return new Clothing(id,sellerId,seller,d.name(),d.category(),d.size(),d.condition(),d.price(),d.stock(),d.description());}
    public long create(User user,ClothingDto d) throws BusinessException {return repository.create(from(0,user.getId(),user.getName(),d));}
    public void update(User user,long id,ClothingDto d) throws BusinessException {
        Clothing existing=get(id);if(!user.canEdit(existing.getSellerId()))throw new BusinessException("Нет права редактировать чужое объявление");
        repository.update(from(id,existing.getSellerId(),existing.getSeller(),d));
    }
    public void delete(User user,long id) throws BusinessException {Clothing c=get(id);if(!user.canEdit(c.getSellerId()))throw new BusinessException("Нет права удаления");repository.delete(id);}
}
