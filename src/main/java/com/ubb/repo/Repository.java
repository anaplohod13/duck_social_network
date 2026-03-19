package com.ubb.repo;

public interface Repository <ID,E>{
 E save( E e);
 E delete (ID id);
 E find(ID id);
 Iterable<E> getAll() ;
 long size();

}
